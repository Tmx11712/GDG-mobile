# Toko Medan Assistant — Hybrid On-Device Agent for Android

Built at the **GDG Medan** workshop (*Build a Hybrid On-Device Agent for Android* codelab).

**Toko Medan Assistant** is an Android chat agent (Jetpack Compose + Kotlin Coroutines) that looks up, lists, and cancels orders by calling Kotlin app functions (`OrderTools`). It runs locally on **Gemini Nano 4** via ML Kit GenAI when supported, and falls back to **Gemini in the Cloud** via Firebase AI Logic everywhere else.

## Architecture

- **`OrderRepository` & `OrderTools`:** Model-agnostic Kotlin tools (`get_order_status`, `list_recent_orders`, `cancel_order`) with regex ID validation (`^[A-Z]\d{3}$`) and human-in-the-loop cancel confirmation (`pendingCancel`).
- **`HybridWriter`:** Single-turn hybrid inference (`InferenceMode.PREFER_ON_DEVICE`) on Firebase AI Logic.
- **`CloudAgentEngine`:** Multi-turn function-calling loop powered by Firebase AI Logic (`gemini-3.5-flash-lite`, `temperature = 0f`).
- **`OnDeviceAgentEngine`:** Multi-turn function-calling loop on Gemini Nano 4 Fast via ML Kit's Prompt API.
- **`AgentRouter` & `FallbackEngine`:** Checks `FeatureStatus.AVAILABLE` at startup and automatically falls back to cloud if on-device inference fails or hits AICore quota.

## Setup

1. Create a Firebase project and register an Android app with package `id.lumio.tokomedan`.
2. Place `google-services.json` in `app/google-services.json` (git-ignored).
3. Enable **Firebase AI Logic** (Gemini Developer API) in the Firebase Console.
4. Run the app, copy the `DebugAppCheckProvider` UUID from Logcat, and add it under **Firebase Console > App Check > Apps > Manage debug tokens**.
