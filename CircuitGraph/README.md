# Circuit Graph Solver

> **College Subject Project** — Built as a university course project and received strong praise from instructors and peers for the depth of its implementation and the quality of the GUI.

A two-part circuit analysis tool that lets you **draw electrical networks visually** and solve for branch voltages and currents using graph-theory-based methods. The Java GUI handles the visual side; the Python engine does the math.

---

## How It Works — The Big Picture

The project has two components that work **together**:

```
[Java GUI] ──draw circuit──► writes graphInfo.txt ──► [Python solver] ──► prints results ──► [Java GUI displays them]
```

1. You draw nodes and branches on a canvas in Java
2. Hit **Simulate** — Java writes the circuit to a text file and calls the Python script
3. Python solves the system using matrix methods and prints branch voltages and currents
4. Java reads the output, colors the **spanning tree branches red**, and shows results in a dialog
5. Optionally, Java opens `output.txt` which contains all the full matrices (A, B, C, etc.)

---

## Components

### `AutomataEditor.java` — The Java GUI

A full Swing-based circuit editor built on a grid canvas. Everything is interactive:

**Drawing tools (toolbar):**
- **Create Node** — click anywhere on the canvas to place a node (auto-labeled 1, 2, 3...)
- **Create Branch** — click two nodes to connect them; a dialog opens to configure the branch
- **Delete Mode** — click a node or branch to remove it
- **Default Mode** — pan/view without creating anything

**Branch configuration dialog** (opens when you connect two nodes):
- Branch label (e.g. `a`, `b`, `c`)
- Resistor / Conductance value (Ω or S)
- Voltage source value (V)
- Current source value (A)
- **Parallel branch** option — draws a bezier curve above or below the straight line

**Simulation controls:**
- Choose **Tie-Set** (loop/mesh analysis) or **Cut-Set** (node analysis)
- **Auto tree detect** toggle — let Kruskal find the spanning tree automatically, or type branch labels manually to specify your own tree
- Hit **Simulate** to run the Python solver in the background

**After simulation:**
- Tree branches are highlighted **red** on the canvas
- A dialog shows all branch voltages and currents
- Click OK in the dialog to open the full matrix output file

**File operations:**
- **Save** — serializes the graph to `.ser` and saves a PNG screenshot of the canvas
- **Open** — loads a previously saved `.ser` graph
- **Graph Brief** — shows a summary of all branches and their computed values
- **Clear Canvas** — wipes everything

---

### `Cad.py` — The Python Solver

A terminal-driven solver. The Java GUI calls it automatically, but you can also run it standalone.

**What it does:**

1. Reads the circuit from `meta/graphInfo.txt`
2. Builds the **Incidence Matrix (A)** from nodes and branches
3. Uses **Kruskal's Algorithm** to find the Minimum Spanning Tree (unless you specify one manually)
4. Handles **singular A_T** — if the default tree produces a singular submatrix, it automatically swaps branches until a non-singular tree is found
5. Constructs the **Tie-Set Matrix (B)** and **Cut-Set Matrix (C)**
6. Solves the system and writes full matrix output to `meta/output.txt`

**CLI usage:**

```bash
# Tie-Set (loop) analysis, auto tree detection
python Cad.py T on

# Cut-Set (node) analysis, auto tree detection
python Cad.py C on

# Tie-Set with manually specified tree branches (e.g. branches a, b, c)
python Cad.py T offabc
```

**Input file format** (`meta/graphInfo.txt`):

```
Nodes:
1 2 3 4

Branches:
a 1 2 10 5 0
b 2 3 5 0 0
c 3 1 5 0 0
```

Each branch line: `label  from_node  to_node  component_value  voltage_source  current_source`

**Output printed to stdout** (parsed by Java):

```
a b c ---
         V            I
a [1.5]  [0.3]
b [2.0]  [0.4]
...
```

**Full matrices written to** `meta/output.txt`: A, B_T, B_L, C_T, C_L, B, C

---

## Solving Methods

### Tie-Set (Loop/Mesh Analysis)
Uses the fundamental loop matrix **B** and branch impedances **Z_B**:

```
I_L = inv(B · Z_B · Bᵀ) · (B · E_B − B · Z_B · I_B)
J_B = Bᵀ · I_L
V_B = Z_B · (J_B + I_B) − E_B
```

### Cut-Set (Node Analysis)
Uses the fundamental cut-set matrix **C** and branch admittances **Y_B**:

```
E_N = inv(C · Y_B · Cᵀ) · (C · I_B − C · Y_B · E_B)
V_B = Cᵀ · E_N
J_B = Y_B · (V_B + E_B) − I_B
```

---

## Project Structure

```
CircuitGraph/
├── src/gui/
│   ├── AutomataEditor.java    # Java GUI (main entry point)
│   └── Cad.py                 # Python circuit solver
├── meta/
│   ├── graphInfo.txt          # Auto-generated circuit description (Java → Python)
│   └── output.txt             # Auto-generated matrix results (Python → user)
└── graphs/
    └── *.ser                  # Saved graph files
```

---

## Requirements

**Java side:**
- Java 8+ (uses Swing, serialization, `Desktop.open()`)
- No external dependencies

**Python side:**
```bash
pip install numpy
```

---

## Running

**Java GUI** (main entry point):
```bash
javac AutomataEditor.java
java gui.AutomataEditor
```

Or run directly from any Java IDE (Eclipse, IntelliJ, etc.).

> **Note:** The hardcoded paths in the Java and Python files point to the original dev machine (`/home/mo2men/...`). Update these paths in `AutomataEditor.java` (`writeInfoToFile`, `runPythonScript`, `showGraphBrief`) and in `Cad.py` (`infoPath`, output file path) before running on a new machine.
