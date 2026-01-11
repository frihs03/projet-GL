`> [1, 0] Program
   +> ListDeclClass [List with 0 elements]
   `> [1, 0] Main
      +> ListDeclVar [List with 1 elements]
      |  []> [2, 12] DeclVar
      |      +> [2, 4] Identifier (boolean)
      |      +> [2, 12] Identifier (cond)
      |      `> [2, 17] Initialization
      |         `> [2, 19] BooleanLiteral (true)
      `> ListInst [List with 1 elements]
         []> [3, 4] IfThenElse
             +> [3, 8] Identifier (cond)
             +> ListInst [List with 1 elements]
             |  []> Print
             |      `> ListExpr [List with 1 elements]
             |         []> [4, 14] StringLiteral ("ok")
             `> ListInst [List with 0 elements]
