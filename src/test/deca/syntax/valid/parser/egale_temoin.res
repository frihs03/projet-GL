`> [1, 0] Program
   +> ListDeclClass [List with 0 elements]
   `> [1, 0] Main
      +> ListDeclVar [List with 3 elements]
      |  []> [2, 12] DeclVar
      |  ||  +> [2, 4] Identifier (boolean)
      |  ||  +> [2, 12] Identifier (x)
      |  ||  `> [2, 14] Initialization
      |  ||     `> [2, 16] BooleanLiteral (true)
      |  []> [3, 12] DeclVar
      |  ||  +> [3, 4] Identifier (boolean)
      |  ||  +> [3, 12] Identifier (y)
      |  ||  `> [3, 14] Initialization
      |  ||     `> [3, 16] BooleanLiteral (false)
      |  []> [4, 12] DeclVar
      |      +> [4, 4] Identifier (boolean)
      |      +> [4, 12] Identifier (z)
      |      `> NoInitialization
      `> ListInst [List with 2 elements]
         []> [5, 4] Assign
         ||  +> [5, 4] Identifier (z)
         ||  `> [5, 8] Equals
         ||     +> [5, 8] Identifier (x)
         ||     `> [5, 13] Identifier (y)
         []> Print
             `> ListExpr [List with 1 elements]
                []> [6, 10] Identifier (z)
