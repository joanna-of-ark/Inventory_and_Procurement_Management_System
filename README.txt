Mostly ai ang gui n debug kc daming modules, nakakatamad icode n aralen lahat

School Supplies Inventory System (SSIS) - Swing GUI (in-memory, empty, no database yet)

RUN
  extract all; open main.java properties; enable project specific settings; compliance level 21; project => clean SSIS_Prototype => Run as Java Application

LOGINS (the only data that exists at start)
  admin / admin123            Admin (sees every module)
  staff / staff123            Inventory Staff
  purchasing / purchasing123  Purchasing Officer

FIRST-RUN ORDER (everything else starts empty)
  Admin : Items > Categories tab (add a category) > Items tab (add items) > Suppliers (add a supplier)
  Then  : Purchase Orders (create + Receive) > Stock-In/Out/QC > Quality Check > Stock-Out

DATABASE LATER
  Only data/Store.java talks to "storage". Keep its method names, replace the bodies with JDBC.
  Delete seed() (the 3 accounts) when users come from the users table.
