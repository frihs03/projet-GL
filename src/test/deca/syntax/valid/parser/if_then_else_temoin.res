`> [1, 0] Program
   +> ListDeclClass [List with 0 elements]
   `> [1, 0] Main
      +> ListDeclVar [List with 2 elements]
      |  []> [2, 8] DeclVar
      |  ||  +> [2, 4] Identifier (int)
      |  ||  +> [2, 8] Identifier (x)
      |  ||  `> [2, 10] Initialization
      |  ||     `> [2, 12] Int (5)
      |  []> [3, 12] DeclVar
      |      +> [3, 4] Identifier (boolean)
      |      +> [3, 12] Identifier (cond)
      |      `> [3, 17] Initialization
      |         `> [3, 19] BooleanLiteral (true)
      `> ListInst [List with 2 elements]
         []> [5, 4] IfThenElse
         ||  +> [5, 8] Identifier (cond)
         ||  +> ListInst [List with 1 elements]
         ||  |  []> [6, 8] Println
         ||  |      `> ListExpr [List with 1 elements]
         ||  |         []> [6, 16] StringLiteral ("then branch")
         ||  `> ListInst [List with 1 elements]
         ||     []> [8, 8] Println
         ||         `> ListExpr [List with 1 elements]
         ||            []> [8, 16] StringLiteral ("else branch")
         []> [11, 4] IfThenElse
             +> [11, 8] Greater
             |  +> [11, 8] Identifier (x)
             |  `> [11, 12] Int (3)
             +> ListInst [List with 1 elements]
             |  []> [12, 8] Println
             |      `> ListExpr [List with 1 elements]
             |         []> [12, 16] StringLiteral ("x is greater than 3")
             `> ListInst [List with 1 elements]
                []> [14, 8] Println
                    `> ListExpr [List with 1 elements]
                       []> [14, 16] StringLiteral ("x is smaller or equal to 3")
