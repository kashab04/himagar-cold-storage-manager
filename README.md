# 🥔 Himagar — Cold Storage Manager

A Java desktop application for managing farmers' crops in a Bangladeshi cold storage (*himagar*).
Check crops in, calculate storage rent in BDT, search the inventory, and check lots out with a printed-style receipt.
Available as a **web app** (phones and computers) and a **Java desktop app**.

![Java](https://img.shields.io/badge/Java-17%2B-orange) ![Swing](https://img.shields.io/badge/UI-Java%20Swing-blue) ![Maven](https://img.shields.io/badge/Build-Maven-red) ![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey)

| Light mode | Dark mode |
|---|---|
| ![Light mode](docs/light.png) | ![Dark mode](docs/dark.png) |

---

## 🌐 Use it online (no install)

**👉 [Open Himagar in your browser](https://kashab04.github.io/himagar-cold-storage-manager/)**

Works on **Android, iPhone, Windows, macOS and Linux** in any modern browser.
To use it like an app, add it to your home screen:
- **Android (Chrome):** menu ⋮ → **Add to Home screen** / **Install app**
- **iPhone (Safari):** Share → **Add to Home Screen**

Data is saved in your own browser. Use **⬇ CSV** to download a copy.

---

## ⬇️ Desktop app (Java)

1. Install **Java 17 or newer** (free: [adoptium.net](https://adoptium.net)).
2. Download **[`HimagarManager.jar`](https://github.com/kashab04/himagar-cold-storage-manager/raw/main/download/HimagarManager.jar)** (22 KB).
3. Double-click the file to open the app.
   - On macOS, if it is blocked the first time: right-click the file → **Open** → **Open**.
   - Or run it from a terminal: `java -jar HimagarManager.jar`

---

## ✨ Features

| Feature | Details |
|---|---|
| Crop check-in | Potato at **6.00 BDT/kg**, other crops (onion, carrot, tomato…) at **7.50 BDT/kg** |
| Auto Lot ID | `B-101`, `B-102`, `B-103` … generated automatically |
| Input validation | Rejects empty names, invalid phone numbers and zero/negative weight |
| Capacity limit | 10,000 kg facility, with a live progress bar of space used |
| Live search | Filter by farmer name, lot ID, phone or crop while typing |
| Check-out receipt | Weight, sacks (~50 kg *bosta*), rate and total rent |
| Auto save | Every change is saved to a CSV file and reloaded on the next start |
| Light / Dark mode | Switch theme with one click |

---

## 🛠️ Build from Source

Requires **JDK 17+** and **Maven 3.8+**.

```bash
git clone https://github.com/kashab04/himagar-cold-storage-manager.git
cd himagar-cold-storage-manager

mvn compile exec:java     # run the app
mvn test                  # run unit tests
mvn package               # build target/HimagarManager.jar
```

Windows `.exe` (PowerShell, uses `jpackage`):

```powershell
.\build-exe.ps1           # output: dist\HimagarManager\HimagarManager.exe
```

Data is stored at `~/HimagarManager/himagar_data.csv`.

---

## 📁 Project Structure

```
src/main/java/com/himagar/
├── model/
│   ├── StoredCrop.java        abstract base class for every crop lot
│   ├── PotatoLot.java         potato lot (6.00 BDT/kg)
│   └── VegetableLot.java      other crop lot (7.50 BDT/kg)
├── service/
│   ├── StorageFacility.java   check-in, check-out, search, capacity, rent totals
│   └── CsvStore.java          CSV save / load
└── ui/
    ├── HimagarApp.java        Swing window and main()
    └── ThemeManager.java      light / dark theme
src/test/java/com/himagar/
└── StorageFacilityTest.java   JUnit 5 tests
docs/
├── index.html                 web app (HTML + CSS + JavaScript, no libraries)
├── manifest.webmanifest       lets phones install it like an app
└── sw.js                      works offline after the first visit
```

---

## 🧱 OOP Design

| Pillar | Where | How |
|---|---|---|
| **Encapsulation** | `StoredCrop`, `VegetableLot`, `StorageFacility` | Fields are `private final`, validated in the constructor, and exposed only through getters. `getAllLots()` returns a read-only copy. |
| **Abstraction** | `StoredCrop` | Declares `rentPerKg()`, `cropLabel()` and `typeCode()` as abstract; each crop type supplies its own. |
| **Inheritance** | `PotatoLot`, `VegetableLot` | Both extend `StoredCrop` and reuse its fields, validation, `getSackCount()` and `getTotalRent()`. |
| **Polymorphism** | `StorageFacility.getTotalRentDue()`, inventory table | One `List<StoredCrop>` holds both types; `getTotalRent()` uses the right rate at runtime. |

---

## 👤 Author

**Kashab Saha** — CSE, Daffodil International University
GitHub: [@kashab04](https://github.com/kashab04)
