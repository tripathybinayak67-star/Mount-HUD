# MountHUD

Client-side Fabric mod for Minecraft 26.1 – 26.4 that adds mount telemetry, pre-tame horse stat inspection, a crosshair Elytra durability badge with a 10% warning beep, and unrestricted 360° camera look while riding boats and mounts.

## Features

- **Pre-tame Horse & Equine Stats**: Aim at any wild or tamed horse, donkey, mule, llama, or camel (up to 10 blocks away) to see its exact top speed in blocks/second (`b/s`), simulated jump height in blocks, max health in hearts, and tamed status.
- **Happy Ghast & Boat Telemetry**: View harness status, rider count (`0/4`–`4/4`), altitude, and live movement speed (`b/s`) while inspecting or riding Happy Ghasts, boats, horses, and other mounts.
- **Crosshair Elytra HUD + 10% Beep**: Shows remaining Elytra durability percentage, exact uses left, and a compact durability bar right beside your crosshair. Pulses red and plays a loud double-beep warning when durability drops to 10% or lower (repeating every 3 seconds while gliding).
- **Free Look on Boats & Mounts**: Removes the vanilla ±105° yaw clamp in boats for full 360° camera freedom automatically. Hold **Left Alt** (rebindable) on any mount to look around freely without steering off course.

## Controls

| Keybind | Default | Action |
| :--- | :--- | :--- |
| Mount Free Look | `Left Alt` | Hold while riding any mount to look around freely without steering |
| Toggle MountHUD | `H` | Toggle the HUD overlay on or off |

## Configuration

A config file is created automatically at `config/mounthud.json` on first launch:

```json
{
  "hudEnabled": true,
  "showHorseStats": true,
  "showMountTelemetry": true,
  "showElytraHud": true,
  "elytraAlertPercent": 10,
  "elytraAlertVolume": 1.0,
  "unlockBoatCamera": true,
  "mountFreeLookEnabled": true,
  "inspectRange": 10.0
}
```

## Building from Source

Requires Java 25:

```bash
./gradlew build
```

The built JAR is written to `build/libs/mounthud-1.0.0.jar`.

## License

MIT
