/*
 * Copyright (c) 2024 DigitalChickenLabs
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package org.firstinspires.ftc.robotcontroller.external.samples

import com.qualcomm.hardware.digitalchickenlabs.OctoQuad
import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.Gamepad

import org.firstinspires.ftc.robotcore.external.Telemetry

import java.util.ArrayList
import java.util.Stack

/*
 * This OpMode illustrates how to use the DigitalChickenLabs OctoQuad Quadrature Encoder & Pulse Width Interface Module.
 *
 *   The OctoQuad has 8 input channels that can used to read either Relative Quadrature Encoders or Pulse-Width Absolute Encoder inputs.
 *   Relative Quadrature encoders are found on most FTC motors, and some stand-alone position sensors like the REV Thru-Bore encoder.
 *   Pulse-Width encoders are less common. The REV Thru-Bore encoder can provide its absolute position via a variable pulse width,
 *   as can several sonar rangefinders such as the MaxBotix MB1000 series.
 *
 * This OpMode assumes that the OctoQuad is attached to an I2C interface named "octoquad" in the robot configuration.
 *
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 *
 * Select, Init and run the "OctoQuad Configuration Tool" OpMode
 * Read the blue User-Interface tips at the top of the telemetry screen.
 * Use the UI buttons to navigate the menu and make any desired changes to the OctoQuad configuration.
 * Use the Program Settings To FLASH option to make any changes permanent.
 *
 * See the sensor's product page: https://www.tindie.com/products/digitalchickenlabs/octoquad-8ch-quadrature-pulse-width-decoder/
 */
@TeleOp(name = "OctoQuad Configuration Tool (Kotlin)", group = "OctoQuad")
@Disabled
class UtilityOctoQuadConfigMenu : LinearOpMode() {
    private val rootMenu = TelemetryMenu.MenuElement("OctoQuad Config Menu", true)
    private val menuHwInfo = TelemetryMenu.MenuElement("Hardware Information", false)
    private lateinit var optionI2cResetMode: TelemetryMenu.EnumOption
    private lateinit var optionChannelBankConfig: TelemetryMenu.EnumOption

    private val menuEncoderDirections = TelemetryMenu.MenuElement("Set Encoder Directions", false)
    private lateinit var optionsEncoderDirections: Array<TelemetryMenu.BooleanOption>

    private val menuVelocityIntervals = TelemetryMenu.MenuElement("Velocity Measurement Intervals", false)
    private lateinit var optionsVelocityIntervals: Array<TelemetryMenu.IntegerOption>

    private val menuAbsParams = TelemetryMenu.MenuElement("Abs. Encoder Pulse Width Params", false)
    private lateinit var optionsAbsParamsMax: Array<TelemetryMenu.IntegerOption>
    private lateinit var optionsAbsParamsMin: Array<TelemetryMenu.IntegerOption>
    private lateinit var optionsAbsParamsWrapTracking: Array<TelemetryMenu.BooleanOption>

    private lateinit var optionProgramToFlash: TelemetryMenu.OptionElement
    private lateinit var optionSendToRAM: TelemetryMenu.OptionElement

    private lateinit var optionExit: TelemetryMenu.StaticClickableOption

    private lateinit var octoquad: OctoQuad

    private var error = false

    override fun runOpMode() {
        octoquad = hardwareMap.getAll(OctoQuad::class.java).get(0)

        if (octoquad.chipId != OctoQuad.OCTOQUAD_CHIP_ID) {
            telemetry.addLine("Error: cannot communicate with OctoQuad. Check your wiring and configuration and try again")
            telemetry.update()

            error = true
        } else {
            if (octoquad.firmwareVersion.maj != OctoQuad.SUPPORTED_FW_VERSION_MAJ) {
                telemetry.addLine("Error: The OctoQuad is running a different major firmware version than this driver was built for. Cannot run configuration tool")
                telemetry.update()

                error = true
            }
        }

        if (error) {
            waitForStart()
            return
        }

        telemetry.addLine("Retrieving current configuration from OctoQuad")
        telemetry.update()

        optionExit = object : TelemetryMenu.StaticClickableOption("Exit configuration menu") {
            override fun onClick() { // called on OpMode thread
                requestOpModeStop()
            }
        }

        optionI2cResetMode = TelemetryMenu.EnumOption("I2C Reset Mode", OctoQuad.I2cRecoveryMode.values(), octoquad.i2cRecoveryMode)
        optionChannelBankConfig = TelemetryMenu.EnumOption("Channel Bank Modes", OctoQuad.ChannelBankConfig.values(), octoquad.channelBankConfig)

        menuHwInfo.addChild(TelemetryMenu.StaticItem("Board Firmware: v" + octoquad.firmwareVersion))
        //menuHwInfo.addChild(new TelemetryMenu.StaticItem("Board unique ID: FIXME"));

        optionsEncoderDirections = Array(OctoQuad.NUM_ENCODERS) { i ->
            TelemetryMenu.BooleanOption(
                    String.format("Encoder %d direction", i),
                    octoquad.getSingleEncoderDirection(i) == OctoQuad.EncoderDirection.REVERSE,
                    "-",
                    "+")
        }
        menuEncoderDirections.addChildren(optionsEncoderDirections)

        optionsVelocityIntervals = Array(OctoQuad.NUM_ENCODERS) { i ->
            TelemetryMenu.IntegerOption(
                    String.format("Chan %d velocity intvl", i),
                    OctoQuad.MIN_VELOCITY_MEASUREMENT_INTERVAL_MS,
                    OctoQuad.MAX_VELOCITY_MEASUREMENT_INTERVAL_MS,
                    octoquad.getSingleVelocitySampleInterval(i))
        }
        menuVelocityIntervals.addChildren(optionsVelocityIntervals)

        // Read each channel's pulse width params once, matching the Java version's single read per channel.
        val absParams = Array(OctoQuad.NUM_ENCODERS) { i -> octoquad.getSingleChannelPulseWidthParams(i) }

        optionsAbsParamsMax = Array(OctoQuad.NUM_ENCODERS) { i ->
            TelemetryMenu.IntegerOption(
                    String.format("Chan %d max pulse length", i),
                    OctoQuad.MIN_PULSE_WIDTH_US,
                    OctoQuad.MAX_PULSE_WIDTH_US,
                    absParams[i].max_length_us)
        }

        optionsAbsParamsMin = Array(OctoQuad.NUM_ENCODERS) { i ->
            TelemetryMenu.IntegerOption(
                    String.format("Chan %d min pulse length", i),
                    OctoQuad.MIN_PULSE_WIDTH_US,
                    OctoQuad.MAX_PULSE_WIDTH_US,
                    absParams[i].min_length_us)
        }

        optionsAbsParamsWrapTracking = Array(OctoQuad.NUM_ENCODERS) { i ->
            TelemetryMenu.BooleanOption(
                    String.format("Chan %d wrap tracking enabled", i),
                    octoquad.getSingleChannelPulseWidthTracksWrap(i),
                    "yes",
                    "no")
        }
        menuAbsParams.addChildren(optionsAbsParamsMin)
        menuAbsParams.addChildren(optionsAbsParamsMax)
        menuAbsParams.addChildren(optionsAbsParamsWrapTracking)

        optionProgramToFlash = object : TelemetryMenu.OptionElement() {
            val name = "Program Settings to FLASH"
            var lastClickTime: Long = 0

            override fun getDisplayText(): String {
                return if (lastClickTime == 0L) {
                    name
                } else {
                    if (System.currentTimeMillis() - lastClickTime < 1000) {
                        name + " **OK**"
                    } else {
                        lastClickTime = 0
                        name
                    }
                }
            }

            override fun onClick() {
                sendSettingsToRam()
                octoquad.saveParametersToFlash()
                lastClickTime = System.currentTimeMillis()
            }
        }

        optionSendToRAM = object : TelemetryMenu.OptionElement() {
            val name = "Send Settings to RAM"
            var lastClickTime: Long = 0

            override fun getDisplayText(): String {
                return if (lastClickTime == 0L) {
                    name
                } else {
                    if (System.currentTimeMillis() - lastClickTime < 1000) {
                        name + " **OK**"
                    } else {
                        lastClickTime = 0
                        name
                    }
                }
            }

            override fun onClick() {
                sendSettingsToRam()
                lastClickTime = System.currentTimeMillis()
            }
        }

        rootMenu.addChild(menuHwInfo)
        rootMenu.addChild(optionI2cResetMode)
        rootMenu.addChild(optionChannelBankConfig)
        rootMenu.addChild(menuEncoderDirections)
        rootMenu.addChild(menuVelocityIntervals)
        rootMenu.addChild(menuAbsParams)
        rootMenu.addChild(optionProgramToFlash)
        rootMenu.addChild(optionSendToRAM)
        rootMenu.addChild(optionExit)

        val menu = TelemetryMenu(telemetry, rootMenu)

        while (!isStopRequested) {
            menu.loop(gamepad1)
            telemetry.update()
            sleep(20)
        }
    }

    private fun sendSettingsToRam() {
        for (i in 0 until OctoQuad.NUM_ENCODERS) {
            octoquad.setSingleEncoderDirection(i, if (optionsEncoderDirections[i].getValue()) OctoQuad.EncoderDirection.REVERSE else OctoQuad.EncoderDirection.FORWARD)
            octoquad.setSingleVelocitySampleInterval(i, optionsVelocityIntervals[i].getValue())

            val params = OctoQuad.ChannelPulseWidthParams()
            params.max_length_us = optionsAbsParamsMax[i].getValue()
            params.min_length_us = optionsAbsParamsMin[i].getValue()

            octoquad.setSingleChannelPulseWidthParams(i, params)
            octoquad.setSingleChannelPulseWidthTracksWrap(i, optionsAbsParamsWrapTracking[i].`val`)
        }

        octoquad.setI2cRecoveryMode(optionI2cResetMode.getValue() as OctoQuad.I2cRecoveryMode)
        octoquad.setChannelBankConfig(optionChannelBankConfig.getValue() as OctoQuad.ChannelBankConfig)
    }

    /*
     * Copyright (c) 2023 OpenFTC Team
     *
     * Permission is hereby granted, free of charge, to any person obtaining a copy
     * of this software and associated documentation files (the "Software"), to deal
     * in the Software without restriction, including without limitation the rights
     * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
     * copies of the Software, and to permit persons to whom the Software is
     * furnished to do so, subject to the following conditions:
     *
     * The above copyright notice and this permission notice shall be included in all
     * copies or substantial portions of the Software.
     * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
     * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
     * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
     * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
     * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
     * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
     * SOFTWARE.
     */

    class TelemetryMenu(private val telemetry: Telemetry, private val root: MenuElement) {
        private var currentLevel: MenuElement = root

        private var dpadUpPrev = false
        private var dpadDnPrev = false
        private var dpadRightPrev = false
        private var dpadLeftPrev = false
        private var xPrev = false
        private var lbPrev = false

        private var selectedIdx = 0
        private val selectedIdxStack = Stack<Int>()

        /**
         * TelemetryMenu constructor
         * @param telemetry pass in 'telemetry' from your OpMode
         * @param root the root menu element
         */
        init {
            telemetry.setDisplayFormat(Telemetry.DisplayFormat.HTML)
            telemetry.setMsTransmissionInterval(50)
        }

        /**
         * Call this from inside your loop to put the current menu state into
         * telemetry, and process gamepad inputs for navigating the menu
         * @param gamepad the gamepad you want to use to navigate the menu
         */
        fun loop(gamepad: Gamepad) {
            // Capture current state of the gamepad buttons we care about;
            // We can only look once or we risk a race condition
            val dpadUp = gamepad.dpad_up
            val dpadDn = gamepad.dpad_down
            val dpadRight = gamepad.dpad_right
            val dpadLeft = gamepad.dpad_left
            val x = gamepad.x
            val lb = gamepad.left_bumper

            // Figure out who our children our at this level
            // and figure out which item is currently highlighted
            // with the selection pointer
            val children = currentLevel.children()
            val currentSelection = children.get(selectedIdx)

            // Left and right are inputs to the selected item (if it's an Option)
            if (currentSelection is OptionElement) {
                if (dpadRight && !dpadRightPrev) { // rising edge
                    currentSelection.onRightInput()
                } else if (dpadLeft && !dpadLeftPrev) { // rising edge
                    currentSelection.onLeftInput()
                }
            }

            // Up and down navigate the current selection pointer
            if (dpadUp && !dpadUpPrev) { // rising edge
                selectedIdx-- // Move selection pointer up
            } else if (dpadDn && !dpadDnPrev) { // rising edge
                selectedIdx++ // Move selection pointer down
            }

            // Make selected index sane (don't let it go out of bounds) :eyes:
            if (selectedIdx >= children.size) {
                selectedIdx = children.size - 1
            } else if (selectedIdx < 0) {
                selectedIdx = 0
            }

            // Select: either enter submenu or input to option
            else if (x && !xPrev) { // rising edge
                // Select up element
                if (currentSelection is SpecialUpElement) {
                    // We can only go up if we're not at the root level
                    if (currentLevel != root) {
                        // Restore selection pointer to where it was before
                        selectedIdx = selectedIdxStack.pop()

                        // Change to the parent level
                        currentLevel = currentLevel.parent()!!
                    }
                }
                // Input to option
                else if (currentSelection is OptionElement) {
                    currentSelection.onClick()
                }
                // Enter submenu
                else if (currentSelection is MenuElement) {
                    // Save our current selection pointer so we can restore it
                    // later if the user navigates back up a level
                    selectedIdxStack.push(selectedIdx)

                    // We have no idea what's in the submenu :monkey: so best to
                    // just set the selection pointer to the first element
                    selectedIdx = 0

                    // Now the current level becomes the submenu that the selection
                    // pointer was on
                    currentLevel = currentSelection
                }
            }

            // Go up a level
            else if (lb && !lbPrev) {
                // We can only go up if we're not at the root level
                if (currentLevel != root) {
                    // Restore selection pointer to where it was before
                    selectedIdx = selectedIdxStack.pop()

                    // Change to the parent level
                    currentLevel = currentLevel.parent()!!
                }
            }

            // Save the current button states so that we can look for
            // the rising edge the next time around the loop :)
            dpadUpPrev = dpadUp
            dpadDnPrev = dpadDn
            dpadRightPrev = dpadRight
            dpadLeftPrev = dpadLeft
            xPrev = x
            lbPrev = lb

            // Start building the text display.
            // First, we add the static directions for gamepad operation
            val builder = StringBuilder()
            builder.append("<font color='#119af5' face=monospace>")
            builder.append("Navigate items.....dpad up/down\n")
                    .append("Select.............X or Square\n")
                    .append("Edit option........dpad left/right\n")
                    .append("Up one level.......left bumper\n")
            builder.append("</font>")
            builder.append("\n")

            // Now actually add the menu options. We start by adding the name of the current menu level.
            builder.append("<font face=monospace>")
            builder.append("Current Menu: ").append(currentLevel.name).append("\n")

            // Now we loop through all the child elements of this level and add them
            for (i in 0 until children.size) {
                // If the selection pointer is at this index, put a green dot in the box :)
                if (selectedIdx == i) {
                    builder.append("[<font color=green face=monospace>•</font>] ")
                }
                // Otherwise, just put an empty box
                else {
                    builder.append("[ ] ")
                }

                // Figure out who the selection pointer is pointing at :eyes:
                val e = children.get(i)

                // If it's pointing at a submenu, indicate that it's a submenu to the user
                // by prefixing "> " to the name.
                if (e is MenuElement) {
                    builder.append("> ")
                }

                // Finally, add the element's name
                builder.append(e.getDisplayText())

                // We musn't forget the newline
                builder.append("\n")
            }

            // Don't forget to close the font tag either
            builder.append("</font>")

            // Build the string!!!! :nerd:
            val menu = builder.toString()

            // Add it to telemetry
            telemetry.addLine(menu)
        }

        class MenuElement(val name: String, isRoot: Boolean) : Element() {
            private val childElements = ArrayList<Element>()

            /**
             * Create a new MenuElement; may either be the root menu, or a submenu (set isRoot accordingly)
             * @param name the name for this menu
             * @param isRoot whether this is a root menu, or a submenu
             */
            init {
                // If it's not the root menu, we add the up one level option as the first element
                if (!isRoot) {
                    childElements.add(SpecialUpElement())
                }
            }

            /**
             * Add a child element to this menu (may either be an Option or another menu)
             * @param child the child element to add
             */
            fun addChild(child: Element) {
                child.setParent(this)
                childElements.add(child)
            }

            /**
             * Add multiple child elements to this menu (may either be option, or another menu)
             * @param children the children to add
             */
            fun addChildren(children: Array<out Element>) {
                for (e in children) {
                    e.setParent(this)
                    this.childElements.add(e)
                }
            }

            override fun getDisplayText(): String {
                return name
            }

            fun children(): ArrayList<Element> {
                return childElements
            }
        }

        abstract class OptionElement : Element() {
            /**
             * Override this to get notified when the element is clicked
             */
            open fun onClick() {}

            /**
             * Override this to get notified when the element gets a "left edit" input
             */
            open fun onLeftInput() {}

            /**
             * Override this to get notified when the element gets a "right edit" input
             */
            open fun onRightInput() {}
        }

        class EnumOption : OptionElement {
            protected var idx = 0
            protected var e: Array<out Enum<*>>
            protected var name: String

            constructor(name: String, e: Array<out Enum<*>>) {
                this.e = e
                this.name = name
            }

            constructor(name: String, e: Array<out Enum<*>>, def: Enum<*>) : this(name, e) {
                idx = def.ordinal
            }

            override fun onLeftInput() {
                idx++

                if (idx > e.size - 1) {
                    idx = 0
                }
            }

            override fun onRightInput() {
                idx--

                if (idx < 0) {
                    idx = e.size - 1
                }
            }

            override fun onClick() {
                //onRightInput();
            }

            override fun getDisplayText(): String {
                return String.format("%s: <font color='#e37c07' face=monospace>%s</font>", name, e[idx].name)
            }

            fun getValue(): Enum<*> {
                return e[idx]
            }
        }

        class IntegerOption(protected var name: String, protected var min: Int, protected var max: Int, def: Int) : OptionElement() {
            protected var i: Int = def

            override fun onLeftInput() {
                i--

                if (i < min) {
                    i = max
                }
            }

            override fun onRightInput() {
                i++

                if (i > max) {
                    i = min
                }
            }

            override fun onClick() {
                //onRightInput();
            }

            override fun getDisplayText(): String {
                return String.format("%s: <font color='#e37c07' face=monospace>%d</font>", name, i)
            }

            fun getValue(): Int {
                return i
            }
        }

        class BooleanOption : OptionElement {
            private var name: String
            var `val` = true

            private var customTrue: String? = null
            private var customFalse: String? = null

            constructor(name: String, def: Boolean) {
                this.name = name
                this.`val` = def
            }

            constructor(name: String, def: Boolean, customTrue: String, customFalse: String) : this(name, def) {
                this.customTrue = customTrue
                this.customFalse = customFalse
            }

            override fun onLeftInput() {
                `val` = !`val`
            }

            override fun onRightInput() {
                `val` = !`val`
            }

            override fun onClick() {
                `val` = !`val`
            }

            override fun getDisplayText(): String {
                val valStr: String?

                if (customTrue != null && customFalse != null) {
                    valStr = if (`val`) customTrue else customFalse
                } else {
                    valStr = if (`val`) "true" else "false"
                }

                return String.format("%s: <font color='#e37c07' face=monospace>%s</font>", name, valStr)
            }

            fun getValue(): Boolean {
                return `val`
            }
        }

        /**
         *
         */
        class StaticItem(private val name: String) : OptionElement() {
            override fun getDisplayText(): String {
                return name
            }
        }

        abstract class StaticClickableOption(private val name: String) : OptionElement() {
            abstract override fun onClick()

            override fun getDisplayText(): String {
                return name
            }
        }

        abstract class Element {
            private var parentElement: MenuElement? = null

            fun setParent(parent: MenuElement) {
                this.parentElement = parent
            }

            fun parent(): MenuElement? {
                return parentElement
            }

            abstract fun getDisplayText(): String
        }

        class SpecialUpElement : Element() {
            override fun getDisplayText(): String {
                return "<font color='#119af5' face=monospace>.. ↰ Up One Level</font>"
            }
        }
    }
}
