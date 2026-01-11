lexer grammar DecaLexer;

options {
   language=Java;
   // Tell ANTLR to make the generated lexer class extend the
   // the named class, which is where any supporting code and
   // variables will be placed.
   superClass = AbstractDecaLexer;
}

@members {
}

// Deca lexer rules.


//Mots réservés
ASM : 'asm';
CLASS: 'class';
EXTENDS: 'extends';
ELSE: 'else';
FALSE: 'false';
IF: 'if';
INSTANCEOF: 'instanceof';
NEW: 'new';
NULL: 'null';
READINT: 'readInt';
READFLOAT: 'readFloat';
PRINT: 'print';
PRINTLN: 'println';
PRINTLNX: 'printlnx';
PRINTX: 'printx';
PROTECTED: 'protected';
RETURN: 'return';
THIS: 'this';
TRUE: 'true';
WHILE: 'while';

//Inclusion de fichier
fragment FILENAME: (LETTER|DIGIT|'.'|'-'|'_')+;
INCLUDE: '#include' (' ')* '"' FILENAME '"' {
        doInclude(getText());
        skip();
};


//Identificateurs
fragment LETTER : ('a' .. 'z' | 'A' .. 'Z');
fragment DIGIT: ('0' .. '9');
IDENT: (LETTER | '$' | '_') (LETTER | DIGIT | '$'|'_')*;


//Symboles
LT: '<';
GT: '>';
ASSIGN: '=';
PLUS: '+';
MINUS: '-';
TIMES: '*';
SLASH: '/';
PERCENT: '%';
DOT: '.';
COMMA: ',';
OPARENT: '(';
CPARENT: ')';
OBRACE: '{';
CBRACE: '}';
EXCLAM: '!';
SEMI: ';';
EQUALS: '==';
NEQ: '!=';
GEQ: '>=';
LEQ: '<=';
AND: '&&';
OR: '||';


//Littéraux entiers

fragment POSITIVE_DIGIT: ('1' .. '9');
INT:'0'| POSITIVE_DIGIT (POSITIVE_DIGIT|'0')*;


//Littéraux flottants

fragment NUM: DIGIT+;
fragment SIGN: ('+'|'-')?;
fragment EXP: ('E'|'e') SIGN NUM;
fragment DEC: NUM '.' NUM;
fragment FLOATDEC: (DEC|DEC EXP) ('F'|'f')?;
fragment DIGITHEX: ('0'..'9'|'a'..'f'|'A'..'F');
fragment NUMHEX: DIGITHEX+;
fragment FLOATHEX: ('0x'|'0X') NUMHEX '.' NUMHEX ('P'|'p') SIGN NUM ('F'|'f')?;
FLOAT: FLOATDEC | FLOATHEX;

//Chaîne de caractères

fragment STRING_CAR: ~('"'|'\\'|'\n');
fragment EOL: '\n';
STRING: '"' (STRING_CAR|'\\"'|'\\\\')* '"';
MULTI_LINE_STRING: '"' (STRING_CAR|EOL|'\\"'|'\\\\')* '"';


//Commentaires
COMMENT: '/*' .*? '*/' { skip(); };
COMMENT_LINE: '//' ~[\r\n]* { skip(); };

//Séparateurs
WS: (' '|'\t'|'\r'|'\n')+ { skip(); };
