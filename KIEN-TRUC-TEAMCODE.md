# 🏗️ Kiến trúc code trong TeamCode — Subsystem + Hardware Class

> Mô hình "clean" áp dụng cho **code của bạn** (module `TeamCode`).
> Module `FtcRobotController/` giữ nguyên là sample chuẩn, KHÔNG áp dụng kiến trúc này.

## Cây thư mục

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
├── hardware/
│   └── Robot.kt            # Gom tất cả subsystem vào 1 chỗ
├── subsystems/
│   ├── Drivetrain.kt       # Di chuyển (left_drive, right_drive)
│   └── Arm.kt              # Tay + kẹp (arm, claw)  ← ví dụ, bỏ nếu chưa có
├── opmodes/
│   ├── MainTeleOp.kt       # Điều khiển tay — chỉ gọi subsystem
│   └── MainAutonomous.kt   # Tự hành — chỉ gọi subsystem
└── HelloKotlin.kt          # OpMode tối giản ban đầu (không cần phần cứng)
```

## Ý tưởng cốt lõi

```
OpMode (đọc gamepad)  ──►  Robot  ──►  Subsystem  ──►  motor/servo/cảm biến
   "ra lệnh"                "gom"      "biết cách làm"      "phần cứng"
```

- **Subsystem** = một cụm chức năng (Drivetrain, Arm…). Nó GIỮ phần cứng và BIẾT cách điều khiển (`drivePOV`, `openClaw`…). OpMode không cần biết chi tiết.
- **Robot** (Hardware Class) = gom mọi subsystem. OpMode chỉ tạo `Robot(hardwareMap, telemetry)` một lần.
- **OpMode** = rất gọn: đọc gamepad → gọi lệnh subsystem. Logic phần cứng KHÔNG nằm ở đây.

## Vì sao "clean" hơn sample gốc?

| Sample gốc (FTC) | Mô hình này |
|---|---|
| Mọi thứ nhồi trong `runOpMode()` | Tách theo trách nhiệm |
| Lặp code giữa TeleOp và Autonomous | Dùng chung subsystem |
| Khó mở rộng | Thêm cụm mới = thêm 1 file subsystem |
| Sửa 1 motor phải dò khắp file | Sửa đúng 1 chỗ trong subsystem |

## Thêm một cụm mới (ví dụ: Intake)

1. Tạo `subsystems/Intake.kt` theo mẫu `Arm.kt`.
2. Thêm vào `hardware/Robot.kt`: `val intake = Intake(hardwareMap, telemetry)`.
3. Dùng trong OpMode: `robot.intake.run()`.

## Lưu ý quan trọng

- Tên thiết bị trong subsystem (`"left_drive"`, `"arm"`…) **phải trùng** với "Configure Robot" trên app RC.
- `Arm` là ví dụ cần servo `claw` + motor `arm`. **Nếu robot bạn chưa có**, xóa dòng `val arm = ...` trong `Robot.kt` (và subsystem Arm) để tránh lỗi "device not found" lúc chạy.
- Đã build thật (`compileDebugKotlin`): **BUILD SUCCESSFUL, 0 lỗi**.
