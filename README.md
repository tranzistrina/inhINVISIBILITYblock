# inhINVISIBILITYblock

Paper 26.2 plugin for per-player virtual blocks. A virtual block is sent with `Player#sendBlockChange` to one player only; the real world is never changed.

## Current implementation

- per-player virtual block state indexed by viewer and chunk;
- `BlockData`, including block states such as facing, age, lit, waterlogged and open;
- YAML persistence in `plugins/inhINVISIBILITYblock/blocks.yml`;
- configurable `view-distance` and persistent/interactive defaults;
- resynchronization after join, respawn, teleport, world change and chunk changes;
- restoration of the real block when a fake block is removed or leaves the configured radius;
- real block changes are followed by a fake-state refresh;
- custom `VirtualBlockInteractEvent` and `VirtualBlockBreakEvent`;
- public `InvisibilityBlockAPI` registered through Bukkit ServicesManager;
- no NMS dependency in the first version.

The packet layer is isolated in `packet/BlockPacketAdapter.java`. It currently uses the stable Paper/Bukkit API and can be replaced by a packet adapter later without changing the manager or API.

## Installation

Copy `build/libs/inhINVISIBILITYblock-1.0.0.jar` into the Paper 26.2 `plugins/` directory and restart the server. The plugin creates `plugins/inhINVISIBILITYblock/config.yml` and `blocks.yml`.

## Configuration

```yaml
view-distance: 64
storage:
  type: yaml
behavior:
  persistent: true
  interactive: true
debug:
  enabled: false
```

The distance is measured in blocks from the player. Blocks outside it are restored to their real server state for that client.

## Commands

Aliases: `/inhinvisibilityblock`, `/iib`

```text
/iib create <player> <x> <y> <z> <block-data>
/iib createhere <player> <block-data>
/iib self <block-data>
/iib remove <player> <x> <y> <z>
/iib removeall <player>
/iib clear
/iib set <player> <x> <y> <z> <block-data>
/iib list <player>
/iib info <player> <x> <y> <z>
/iib debug [player]
```

Examples:

```text
/iib create Steve 100 64 100 minecraft:diamond_block
/iib set Steve 100 64 100 minecraft:oak_stairs[facing=east,half=bottom]
/iib remove Steve 100 64 100
/iib self minecraft:glass
```

`create` fails if a block already exists at the same viewer/position. `set` changes an existing block and does not create a new one.

## Permissions

- `inhinvisibilityblock.admin` — all operations;
- `inhinvisibilityblock.create` — create and self/createhere;
- `inhinvisibilityblock.remove` — remove/clear;
- `inhinvisibilityblock.modify` — set;
- `inhinvisibilityblock.list` — list/info/debug;
- `inhinvisibilityblock.interact` — interact with and break virtual blocks;
- `inhinvisibilityblock.api` — reserved for API integrations.

## Interaction behavior

For a player with a virtual block at the clicked position:

- right click is cancelled before the real block receives the action and emits `VirtualBlockInteractEvent`;
- left click/damage is cancelled and emits `VirtualBlockBreakEvent`;
- if the custom break event is not cancelled, the virtual block is removed and the real `BlockData` is sent back to that player;
- other players continue to see and interact with the actual world block.

Block Entity GUI/NBT synchronization for chests, furnaces, signs and similar blocks is intentionally not included in version 1. The visual block state is supported; a future adapter can add per-player block entity data.

## API

Obtain the API from Bukkit ServicesManager or:

```java
InvisibilityBlockAPI api = InhInvisibilityBlockPlugin.getAPI();
VirtualBlock block = api.createBlock(player, location, blockData);
api.removeBlock(player, location);
api.hasBlock(player, location);
api.getBlock(player, location);
api.getBlocks(player);
```

## Build

```bash
cd /Users/inh/Desktop/lab/inhClientPATHgraphics
JAVA_HOME=/opt/homebrew/opt/openjdk@25 gradle clean jar --no-daemon
```

Output:

`build/libs/inhINVISIBILITYblock-1.0.0.jar`

## Manual acceptance tests

1. Create a diamond block for Steve; Alex must continue seeing the real block.
2. Break the virtual block as Steve; the real block must not change and Steve must receive its real state.
3. Reconnect Steve; persistent blocks must return.
4. Change the real block with another player; Steve must continue seeing his virtual state.
5. Remove the virtual block; Steve must receive the current real state.
6. Cross a chunk boundary and change worlds; visible virtual blocks must be resynchronized without stale blocks.
7. Create different virtual block types for Steve and Alex at one coordinate; each must see their own version.
8. Run `/iib debug <player>` and verify the per-player count, visible count and loaded chunk count.
