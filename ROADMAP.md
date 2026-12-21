# Gregorius in Cosmo (`gic`) — Development Roadmap

## Completed (`v1.0.0` – `v1.0.9`) — ~85% High-End Core Done
- [x] **13 Custom Astro Multiblocks**: Orbital Siphon, Planetary Core Drill, Nebula Condenser, Space Elevator, Singularity Storage (+ AE2 ME Bridge), Stellar Incubator & Laser Splitter, Large Hadron Collider, Dark Matter & Antimatter Extractor, 2x 32-Slot Endgame Tunnel Assemblers, Quantum Energy Monument, and Quasar Containment Generator.
- [x] **5 Cosmic Fusion Reactors (`MK-IV` – `MK-VIII`)**: `UHV` through `OpV` with toroidal ring renderers and dynamic lighting.
- [x] **Full `HV` -> `OpV` Material, Coil, Casing & Circuit Ladder**: 14 alloys/superconductors (`64A` lossless at `OpV`), 4 heating coils (`12,600K`–`18,000K`), 8 themed casings, 20 circuits (`UEV`–`OpV`), and 5 plasma turbine fuel tiers.
- [x] **Solar System Progression (`Unbound`) & 6-Tier Eye of Harmony**: Dimension-locked mining & siphoning across real Solar System planets/moons (`1:1:1` cryo-coolant loop) and 6 multi-minute star ignition cycles (`180s`–`300s`).
- [x] **Full Recipe Coverage**: Crafting recipes for all 13 multiblock controllers, casings, and cross-dimensional buses/hatches.

## Remaining Backlog (Patch Updates & Community Feedback)
- [ ] **Legacy Multiblock Casing Migration**: Replace `gtceu:atomic_casing` in older `*_shape.txt` structure patterns with the new themed casings (`Orbital Truss`, `Astro-Thermal`, `Quantum Lithography`, `Gravimetric Quasar`).
- [ ] **Stellar Incubator 3D VFX**: Implement animated growing protostar (`0%`–`85%`) and 6-beam laser burst (`85%`–`100%`) inside the rings (using a fast dummy test recipe for render verification).
- [ ] **Server Config (`Subtick Overclock Toggle`) & Sound Effects**: Add a `true/false` config flag to cap subtick overclocking on multiplayer servers and add custom machine working sounds.
- [ ] **ComputerCraft (`CC: Tweaked`) Integration**: Replace custom info panels with native `CC: Tweaked` peripheral support for Lua monitoring of multiblocks.
- [ ] **Secondary & Exotic `Unbound` Dimensions**: Add drilling/siphoning recipes and ore unification for secondary/exotic worlds (`eye`, `triton`, `charon`, `underdeep`, `hive`, `forge`, `lament`) based on worldgen audit and player feedback.