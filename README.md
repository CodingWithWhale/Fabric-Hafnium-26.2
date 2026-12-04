# Hafnium

## About
Hafnium has been in development, for over a year. Ever since the 26.2 has came out. I was thinking about getting best perfomance, but also keeping the same graphics of the game. Well, I found out that Minecraft is very poorly optimised, so I came up with this! I called it Hafnium because... well nearly all optimisation mods are called after elements in the Periodic Table, so is Hafnium. Hafnium is a lustrous, silvery gray, tetravalent transition metal.

## How Hafnium optimizes the game

**Chunk Building & Loading**

- Greedy Meshing - merges coplanar block faces into fewer triangles, so your GPU draws less for the exact same terrain
- Async Chunk Building - chunk meshes are built on background threads, never blocking the render thread
- Smart Compile Budget - chunk compilation is throttled to a small slice of each frame and adapts to your frame time, so worlds load fast without stutter
- Travel-Defer Compiles - while sprinting or flying, far chunks step aside so the chunks you're about to see load first
- Behind-Camera Deferral - chunks that would compile behind your back are parked and built later on worker threads
- Empty Section Fast Path - all-air sections skip the entire build process
- Chunk Load Batching - incoming chunk data is processed in batches instead of one packet at a time
- Instant Chunk Fade - optionally removes the chunk fade-in animation

**Culling — don't render what you can't see**

- Section Occlusion Culling - entities standing in sections hidden behind terrain are skipped entirely
- Fog Culling - sections fully hidden beyond fog distance are skipped (tuned to never eat visible terrain)
- Weather & Cloud Culling - rain, snow and clouds are skipped when they're out of range or pointless to draw
- Front-to-Back Sorting - opaque chunks draw nearest-first so the depth buffer rejects hidden pixels before shading them — a big win on integrated GPUs

**Entities**

- Entity Culling - entities beyond your set distance (16-512 blocks) are skipped before render states are even built
- Bounded Occlusion Raycasts - up to 8 line-of-sight checks per frame cull entities actually hidden behind walls
- Y-Level Culling - skips entities far above or below you, like mobs at the bottom of a cave while you mine at the surface
- Shadow Culling - blob shadows vanish beyond 64 blocks
- Entity Type Batching - entities are sorted by type so identical models draw together
- Block Break Culling - crack animations on distant blocks are skipped
- Block Entity Culling - chests, signs and other block entities are culled by distance *before* the render state is built — huge in chest-heavy bases (plus a per-frame render cap)

**Particles**

- Particle Culling - particles beyond your set distance are removed
- Weather Particle Culling - rain and snow beyond 48 blocks are culled with zero allocation per tick
- Particle Spawn Control - a per-frame spawn cap that automatically tightens under frame-time pressure
- Custom Particle Blacklist - disable any particle type you find annoying

**Lighting & Rendering**

- Lightmap Caching - the lightmap texture skips recalculation when nothing changed
- Text Render Cache - cached text width/layout for chat and GUIs

**Memory & CPU**

- Automatic Memory Trimming - periodically releases idle caches and evicts meshes beyond your render distance
- Allocation Cleanup - hot paths (empty-section scans, weather particle checks) allocate nothing per frame
- GC Tuning Guidance - detects your garbage collector and recommends the optimal JVM flags (ZGC) in-game

**Frame Management**

- Dynamic FPS Limit - lower the frame cap automatically when the window loses focus
- Menu FPS Limit - cap FPS in menus and the pause screen to save power
- Adaptive Render Distance - temporarily drops render distance only while frame time demands it, then restores it (off by default — your render distance stays untouched otherwise)
- Frame Logging - optional CSV output of per-frame timing, GC and compile data for benchmarking

**Interface**

- Liquid Glass UI - a full custom settings screen with real GPU blur, Fresnel edge glow and refraction, with searchable tabs, tooltips and impact ratings on every option
- FPS & Profiler Overlays - FPS, 1% lows, frame time stats, GC pressure and live culling counters
- Benchmark Mode - record frame times for your whole session

## Tests
Hafnium has been tested only on few devices for now - not much data to show. But it is what it is at the moment:
- Office laptop (Microsoft Surface 4):
  ![Vanilla](https://cdn.modrinth.com/data/cached_images/49249c5a5b95d709357066ef92cd5e0c89816af6.jpeg)
  Vanilla
  ![Hafnium](https://cdn.modrinth.com/data/cached_images/4439b490fa4c49e3d0dd9f95bf77085f26f2fa5b.jpeg)
  Hafnium

- Gaming PC (RTX-3070Ti):



## Contacts
Bugs, errors, issue reports please send them to Eternal Studios, ping @nikitarich:
[![Replace this with a description](https://cdn.modrinth.com/data/cached_images/6043526021b541a0b9b3862bb244afad48d9851a.png)](https://discord.gg/UD388S7gZP)
Partnerships, collabs, or looking for a dev: **@nikitarich.**