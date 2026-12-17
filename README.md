# poi-excel-view
Draw Excel sheets with an Android-style view tree, powered by Apache POI.

Tired of hardcoded cell coordinates? 
poi-excel-view brings the Android View framework to Apache POI, it lets you draw Excel sheets the way Android draws UI: build a view tree, measure it, lay it out, and draw it. 
Views draw onto a Canvas(Sheet) with a movable cursor, so you write `write("Hello"); move(1, 1)` instead of `sheet.getRow(3).getCell(2)`.
A Kotlin DSL is also provided to build view trees declaratively.
Powered by Apache POI, with a Kotlin DSL for declarative view trees.


## Features
- Android-style `View` / `ViewGroup` / `Canvas` abstraction over Apache POI
- Measure → Layout → Draw pipeline with `LinearLayout`, `Spacer`, margins, and px units
- Cursor-based `Canvas` API: `write(...)`, `move(dx, dy)` — no hardcoded cell addresses
- Kotlin DSL (`asViewTree { column { row { canvas { ... } } } }`) for declarative trees
- Draw a view tree at any anchor cell via `drawAt(CellAddress(...))`
