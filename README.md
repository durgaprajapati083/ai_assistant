# DK Assistant 🤖📱

A high-performance, native Android AI Chat Assistant designed for fluid, context-aware conversations. Built entirely from scratch using **Java** and **Android Studio**, this application bridges a polished, responsive user interface with a robust, asynchronous networking layer that taps into modern open-source language models.

---

## 🚀 Key Features

* **Advanced API Orchestration:** Powered by **OpenRouter**, utilizing a unified API schema to communicate with top-tier, high-performance open-source models under a single endpoint.
* **Asynchronous Networking Stack:** Integrated **OkHttp** to manage smooth asynchronous background requests via `.enqueue()` and pass authentication tokens securely through request headers.
* **Context-Aware Chat Memory:** Features a sequential message-history tracking loop that pipes previous discussion frames into the active payload, ensuring flawless, human-like thread memory.
* **Polished Real-Time UI Layouts:** Engineered a fast, stateful user interface with real-time left/right message separation (User inputs cleanly pinned to the right, AI responses flowing seamlessly on the left).
* **Dynamic Typography & Formatting:** Features custom text parsing routines that strip messy raw markdown symbols (`**`, `###`) on the fly, instantly rendering them into clean native typography and bold headers.
* **Network & Threading Fail-Safes:** Includes input interaction freezing to prevent user entry spam or background race conditions during active network roundtrips.

---

## 🛠️ Architecture & Tech Stack

* **Platform:** Native Android (API 24+)
* **Language:** Java ☕
* **Networking Client:** OkHttp
* **AI Engine Gateway:** OpenRouter API
* **JSON Serialization:** Native `org.json` architecture
* **UI Structure:** Custom `RelativeLayout` + dynamic `RecyclerView` adapter structures

---

## ⚙️ Setup & Installation

To run this project locally, clone the repository and configure your credentials:

1. Clone the repository:
   ```bash
   git clone [https://github.com/your-username/dk-assistant.git](https://github.com/your-username/dk-assistant.git)
