# Endit26 (`endit26`)

Pure server-side Fabric mod for **Minecraft 26.3** (Java 25, no Fabric API required) that lets server operators customize the End spawn point and obsidian platform location.

## 1-Minute Build Guide (GitHub Actions)

1. Unzip `endit26-fabric-26.3-project.zip` and create a new GitHub repository.
2. Upload all files inside the `endit26/` folder (including `.github/workflows/build.yml`) to the root of your repository and push to `main`.
3. Open the **Actions** tab on GitHub and wait for **Build endit26 (Fabric 26.3)** to finish.
4. Click the completed workflow run and download the **`endit26-fabric-26.3`** artifact to get `endit26-1.0.0.jar`.
5. Drop `endit26-1.0.0.jar` into your server's `mods/` folder and restart the server.

## Commands

All commands require operator permission (level 2+ / `Commands.LEVEL_GAMEMASTERS`):

- `/setendspawn <x> <y> <z>` — Sets and saves the custom End arrival coordinates. Validates against the End dimension's world border and build height (`minY` to `maxY`, ensuring the platform underneath at `y - 1` stays within build limits).
- `/getendspawn` — Displays the currently saved End spawn coordinates.
- `/resetendspawn` — Resets the End spawn coordinates back to vanilla default `(100, 49, 0)` (platform at `(100, 48, 0)`).

## Configuration

Saved automatically to `config/endit26.json`:

```json
{
  "x": 100,
  "y": 49,
  "z": 0
}
```

## Notes on Mixin Targets (Minecraft 26.3)

- `CommandsMixin`: Hooks `Commands.<init>(Commands.CommandSelection, CommandBuildContext)` to register commands with zero Fabric API dependency.
- `EndPortalBlockMixin`: Redirects `ServerLevel.END_SPAWN_POINT` inside `EndPortalBlock.getPortalDestination` so players and entities arrive at the custom coordinates.
- `EndPlatformFeatureMixin`: Modifies the `BlockPos` parameter of `EndPlatformFeature.createEndPlatform(ServerLevelAccessor, BlockPos, boolean)` when it matches the default platform origin `(100, 48, 0)`.

If a Minecraft 26.3 patch changes a method signature or field reference, each Mixin file includes a short inline comment explaining what to adjust.
