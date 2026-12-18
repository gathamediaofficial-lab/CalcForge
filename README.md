# CalcForge 🧮⚡

**CalcForge** is an all-in-one advanced calculator, interactive function grapher, mathematical solver, and unit conversion suite built natively for Android using **Jetpack Compose** and **Material 3**.

Designed for engineers, students, programmers, finance professionals, and daily users, CalcForge combines scientific rigor with a modern, high-performance user experience.

---

## ✨ Features & Modules

### 🧮 1. Scientific & Tape Calculator
- **Natural Math Display**: Live formatted expressions with proper operator hierarchy.
- **Editable Cursor Display**: Insert, delete, and modify complex expressions effortlessly.
- **Audit Tape Sheet**: Track full calculation history with instant recall and notes.
- **Variables & Constants**: Define custom variables (`x`, `y`, `z`, `ans`) and access built-in physical/mathematical constants.
- **Trigonometry & Modes**: Full support for `DEG`, `RAD`, and `GRAD` angle units, hyperbolic functions, logarithms, and factorials.

### 📈 2. Interactive Function Grapher
- **Multi-Function Plotting**: Graph multiple 2D equations simultaneously.
- **Interactive Controls**: Smooth pan, pinch-to-zoom, auto-scaling, and axis grid tracking.
- **Analysis Tools**: Find function roots, extrema, intercepts, and tangent lines.
- **Export & Share**: Export high-resolution graph renderings directly to PNG images.

### 📐 3. Advanced Solvers
- **Calculus & Analysis**: Symbolic and numerical derivatives, definite/indefinite integrals, limits, and Taylor series.
- **Complex Numbers & Linear Algebra**:
  - Full complex arithmetic in polar and rectangular forms.
  - Matrix operations: addition, multiplication, determinants, inverses, transpose, rank, and eigenvalues.
- **Algebra & Polynomials**: Quadratic/cubic equation solvers, systems of linear equations, and roots.
- **Statistics**: Mean, median, standard deviation, variance, quartiles, and regression models.
- **Geometry Solver**: 2D shape areas/perimeters and 3D solid surface areas/volumes with visual parameter guides.

### 🛠️ 4. Specialized Toolsets
- **Programmer Mode**:
  - Multi-base support: Hexadecimal (`HEX`), Decimal (`DEC`), Octal (`OCT`), and Binary (`BIN`).
  - Bitwise operators: `AND`, `OR`, `XOR`, `NOT`, bit shifts (`SHL`, `SHR`, `ROL`, `ROR`).
  - Adjustable word sizes: 8-bit, 16-bit, 32-bit, and 64-bit signed/unsigned toggle.
- **Finance & Investment**:
  - Loan & mortgage amortization schedules.
  - Compound interest, future value, and inflation calculators.
  - Interactive investment growth charts.
- **Retail & Commerce**: Profit margins, markups, discount calculations, break-even analysis, and tip splitting.
- **Health & Fitness**: BMI, BMR, TDEE, estimated body fat percentage, and macro distribution.
- **Date & Time Tools**: Date difference, duration calculation, and working day counters.

### 🔄 5. Unit & Currency Converter
- **Multi-Category Conversion**: Length, Area, Volume, Mass, Speed, Temperature, Energy, Power, Pressure, Data Storage, Fuel Efficiency, and more.
- **Live Search & Swap**: Quickly filter units and swap source/target values.

### 📜 6. History & Data Management
- **Persistent Storage**: Offline persistence powered by **Room Database**.
- **Search & Filter**: Search calculation history by expression or tag.
- **Summary Card Export**: Export formatted calculation summary cards as shareable images.

---

## 🛠 Tech Stack & Architecture

- **Language**: 100% [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design system
- **Architecture**: Modern Android MVVM (Model-View-ViewModel) + Clean Architecture
- **State Management**: Kotlin `StateFlow`, `SharedFlow`, and `LiveData`
- **Database**: [Room](https://developer.android.com/training/data-storage/room) for persistent history logs
- **Preferences**: [Jetpack DataStore](https://developer.android.com/topic/libraries/architecture/datastore) (Preferences)
- **Asynchronous Work**: Kotlin Coroutines
- **Typography**: Custom typography with *JetBrains Mono* and *Space Grotesk*
- **Build System**: Gradle 9.x with Android Gradle Plugin 9.x & KSP (Kotlin Symbol Processing)

---

## 📂 Project Structure

```
CalcForge/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/
│   │   │   ├── MainActivity.kt                # App entry point with Edge-to-Edge setup
│   │   │   ├── data/                          # Room DB, DAOs, Entities, DataStore
│   │   │   ├── domain/                        # Calculation engines (MathEvaluator, Calculus, Matrix, Graph, etc.)
│   │   │   ├── ui/
│   │   │   │   ├── CalcForgeApp.kt            # App navigation & main layout container
│   │   │   │   ├── components/                # Keypads, displays, charts, dropdowns
│   │   │   │   ├── screens/                   # Calculator, Grapher, Solvers, Tools, History, Settings
│   │   │   │   ├── theme/                     # Color palette, Material3 Theme, Typography
│   │   │   │   └── viewmodel/                 # CalculatorViewModel, SolverViewModel, ToolsViewModel, etc.
│   │   │   └── res/                           # Fonts, drawables, strings, color schemes
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Ladybug / 2024.2.1 or newer.
- **Android SDK**: API Level 36 (minSdk 24).
- **JDK**: Java 11 or higher.

### Building & Running

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/your-username/CalcForge.git
   cd CalcForge
   ```

2. **Open in Android Studio**:
   - Open Android Studio and select **Open** -> Navigate to the cloned `CalcForge` directory.

3. **Build Debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run on Device / Emulator**:
   - Select the target device in Android Studio and press **Run** (`Shift + F10`), or deploy via CLI:
   ```bash
   ./gradlew installDebug
   ```

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
