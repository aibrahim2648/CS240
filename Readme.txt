Description
This project adds a Kurdish themed custom instruction set to MARS LE using the CustomAssembly API.
It provides new arithmetic, logic, memory, control flow, and helper instructions with Kurdish style mnemonics, plus a sample program that exercises them.

Special registers
NEWROZ register uses register 26 as a simple status or flag register
REW register reuses the normal return address register 31 ra for gerrl

Main files
KurdishAssembly.java
Location
mars\mips\instructions\customlangs\KurdishAssembly.java
Description
CustomAssembly implementation that defines and registers all Kurdish instructions in populate

KurdishAssembly.jar
Location
mars\mips\instructions\customlangs\KurdishAssembly.jar
Description
Compiled jar containing KurdishAssembly and its inner classes, auto loaded by MARS on startup

krd1.asm
Location
project root next to Mars.jar
Description
Sample program that assembles and runs under the Kurdish Assembly language, calling almost every instruction at least once

Instruction set overview

Basic arithmetic and logic all R format
zebr rd, rs, rt
Integer add
rd equals rs plus rt

kem rd, rs, rt  
    Integer subtract  
    rd  equals rs minus rt  

jim rd, rs, rt  
    Integer multiply  
    rd  equals rs times rt  

an rd, rs, rt  
    Bitwise AND  
    rd  equals rs AND rt  

anor rd, rs, rt  
    Bitwise OR  
    rd  equals rs OR rt  

nek rd, rs  
    Bitwise NOT  
    rd  equals NOT rs  

Memory helpers aligned data memory
These use an I format encoding, but the implementation ignores the base register and always uses the data segment base 0x10010000 with a word index.
This guarantees word aligned accesses so there are no misaligned address exceptions.

bar rt, offset(rs)  
    Load word  
    Effective address  
    addr  equals 0x10010000 plus 4 times offset  
    rt  equals MEM addr  

dan rs, offset(rt)  
    Store word  
    Effective address  
    addr  equals 0x10010000 plus 4 times offset  
    MEM addr  equals rs  

bak rs, rt, label  
    Branch if equal  
    If value in rs equals value in rt  
    branch to label using MARS branch offset logic  

hele label  
    Unconditional jump  
    Jumps directly to label, like j label  

gerrl label  
    Jump and link with Kurdish name  
    Saves PC plus 4 into REW register  31, same as ra  
    Then jumps to label target  

slav rs  
    Prints a Kurdish style greeting with the value in rs  
    Output looks like  
    Slav  value  

newroz  
    Resets NEWROZ flag register  register 26  to zero  

cefer rstart, rend  
    Clears all registers from rstart through rend inclusive  
    Skips register 0 so zero is preserved  

zagchk rs, rlow, rhigh  
    Range check  
    Reads values in rs, rlow, rhigh  
    If value in rs is between rlow and rhigh inclusive  
        NEWROZ register 26 is set to 1  
    otherwise it is set to 0  

peshgt rd, rs, rt  
    Set on greater than  
    If value in rs greater than value in rt  
        rd set to 1  
    else  
        rd set to 0  

doxt rs, rt  
    Swap registers  
    Exchanges the contents of rs and rt  

maladr rd, base, index  
    Address helper  
    rd  equals base plus index times 4  
    Useful for array indexing with word sized elements  

kurdrr rd, rs, shamt  
    Rotate right  
    Rotates the 32 bit value in rs to the right by shamt bits  
    Stores result in rd  

xalas  
    Halt instruction  
    Throws a ProcessingException with message  
    Program halted by XALAS  
    MARS reports this as a runtime exception.  
    This is expected behavior and is how the instruction stops the program.

Compile the custom language into the out folder
javac -cp .;Mars.jar -d out mars\mips\instructions\customlangs\KurdishAssembly.java
Then create KurdishAssembly.jar including the main class and all inner classes.
You can either list them individually Command Prompt style or use PowerShell with a wildcard.

Command Prompt version listing each class
Then create KurdishAssembly.jar including the main class and all inner classes.
You can either list them individually Command Prompt style or use PowerShell with a wildcard.

The program exercises basic arithmetic and logic instructions  
It stores and loads a word through dan and bar  
It uses newroz, zagchk, cefer, peshgt, doxt and maladr  
It tests bak and hele for branching and jumping  
It calls Func1 using gerrl and uses kurdrr and slav  
At the label HaltHere it executes xalas  
MARS then reports a runtime exception with the message  
Program halted by XALAS  
