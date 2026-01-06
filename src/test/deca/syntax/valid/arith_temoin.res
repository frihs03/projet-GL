`> [1, 0] Program
   +> ListDeclClass [List with 0 elements]
   `> [1, 0] Main
      +> ListDeclVar [List with 1 elements]
      |  []> [2, 8] DeclVar
      |      +> [2, 4] Identifier (int)
      |      +> [2, 8] Identifier (x)
      |      `> NoInitialization
      `> ListInst [List with 1 elements]
         []> [3, 4] Assign
             +> [3, 4] Identifier (x)
             `> [3, 6] Minus
                +> [3, 6] Plus
                |  +> [3, 6] Multiply
                |  |  +> [3, 6] Int (2)
                |  |  `> [3, 8] Int (5)
                |  `> [3, 10] Int (1)
                `> [3, 12] Divide
                   +> [3, 12] Int (5)
                   `> [3, 14] Int (3)
