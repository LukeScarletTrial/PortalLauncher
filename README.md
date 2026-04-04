# Portal Launcher for iOS - README.md

## Portal Launcher (iOS)
[![Development build](https://github.com/PortalLauncher/Portal-iOS/actions/workflows/development.yml/badge.svg?branch=main)](https://github.com/PortalLauncher/Portal-iOS/actions)
[![Discord](https://img.shields.io/discord/724163890803638273.svg?label=&logo=discord&logoColor=ffffff&color=2ECC71&labelColor=27AE60)](https://discord.gg/portal-launcher)

---

## **Introduction**
**Portal Launcher** is a high-performance Minecraft: Java Edition bridge for iPadOS and iOS, designed to deliver a 1:1 desktop experience on mobile hardware. Built upon the Pojav interpretation layer, it is overhauled with proprietary optimization technologies to solve the unique constraints of the Apple ecosystem.

* **Desktop DNA:** Features a pixel-perfect replica of the official PC Minecraft Launcher UI.
* **MobTimise Engine:** A custom-coded optimization suite that rewrites Java instruction handling for ARM silicon to ensure fluid frame rates.
* **PadLimits Technology:** An intelligent memory governor that monitors RAM in real-time, performing "recalibration pauses" to prevent iPadOS from terminating the app.
* **Integrated Libraries:** Built-in Modrinth and Curseforge browsers for one-tap mod and modpack installations.
* **Flexible Access:** Full support for Microsoft OAuth premium accounts alongside local play capabilities for offline environments.

---

## **Getting Started**
The bridge requires a manual **JIT (Just-In-Time)** activation to function at playable speeds. Without JIT, the game will run at extremely low frame rates or fail to boot.

### **Requirements**
We recommend the following devices on **iOS 14.0** through **iOS 18.x**:
* **Optimal:** iPad Pro (M1, M2, M4 models), iPad Air (M1, M2), or iPad (10th gen).
* **Minimum:** Any A12 Bionic chip or newer (iPhone XS/XR and up).
* **Note:** Devices with less than 4GB of RAM will rely heavily on **PadLimits** recalibration stops to remain stable.

### **Sideloading & Installation**
Portal Launcher is hosted as an IPA for independent sideloading.
1.  **TrollStore (Recommended):** Best for permanent signing and automatic memory limit increases.
2.  **AltStore / SideStore:** Reliable alternatives for non-jailbroken users.
3.  **Manual JIT:** On iOS 17.x and 18.x+, users must use a secondary tool (SideStore, Jitterbug, or a PC debugger) to enable JIT after the app is launched.

---

## **The Tech Stack: MobTimise & PadLimits**
Unlike standard launchers, Portal utilizes a two-layer stability system to bridge the gap between Java and iPadOS:

* **MobTimise:** Forces the JVM to use mobile-efficient renderers (Zink/Vulkan) and clears PC-specific background overhead to save CPU cycles.
* **PadLimits:** Acts as a safety brake. If your iPad’s free memory drops below a critical threshold, the launcher triggers a short "Optimizing..." state to flush the Garbage Collector and prevent a crash.

---

## **Contributors & Credits**
Portal is a specialized fork and would not be possible without the foundational work of the following projects:

* **PojavLauncher / Amethyst:** For the core iOS Java bridge and runtime headers.
* **Zhuowei:** For the original Boardwalk project.
* **The Portal Team:** Development of the MobTimise suite and PC-replica UI.

### **Third Party Components**
* **Caciocavallo / LWJGL3:** [GNU GPLv2 / BSD-3].
* **GL4ES / Mesa 3D:** High-performance OpenGL translation.
* **MetalANGLE:** [BSD 2.0] Providing the Metal graphics bridge.
* **Azul Zulu JDK:** [GNU GPLv2] The Java Runtime environment.
* **Zink:** OpenGL over Vulkan for hardware-accelerated rendering on Apple Silicon.

---
> **Disclaimer:** NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT. Portal Launcher provides a technical bridge for local and authenticated play and is not affiliated with Mojang Studios or Microsoft.
