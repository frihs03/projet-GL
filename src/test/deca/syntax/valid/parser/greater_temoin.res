`> [1, 0] Program
   +> ListDeclClass [List with 0 elements]
   `> [1, 0] Main
      +> ListDeclVar [List with 3 elements]
      |  []> [2, 8] DeclVar
      |  ||  +> [2, 4] Identifier (int)
      |  ||  +> [2, 8] Identifier (x)
      |  ||  `> [2, 10] Initialization
      |  ||     `> [2, 12] Int (5)
      |  []> [3, 10] DeclVar
      |  ||  +> [3, 4] Identifier (float)
      |  ||  +> [3, 10] Identifier (y)
      |  ||  `> [3, 12] Initialization
      |  ||     `> [3, 14] Float (2.0)
      |  []> [4, 12] DeclVar
      |      +> [4, 4] Identifier (boolean)
      |      +> [4, 12] Identifier (z)
      |      `> NoInitialization
      `> ListInst [List with 2 elements]
         []> [5, 4] Assign
         ||  +> [5, 4] Identifier (z)
         ||  `> [5, 8] GreaterOrEqual
         ||     +> [5, 8] Identifier (x)
         ||     `> [5, 13] Identifier (y)
         []> Print
             `> ListExpr [List with 1 elements]
                []> [6, 10] Identifier (z)
