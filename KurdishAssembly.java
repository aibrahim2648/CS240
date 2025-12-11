package mars.mips.instructions.customlangs;
import mars.simulator.*;
import mars.mips.hardware.*;
import mars.*;
import mars.util.*;
import mars.mips.instructions.*;

public class KurdishAssembly extends CustomAssembly {

    // Use a normal GP register as the "status" flag register $NEWROZ
    private static final int NEWROZ_REG = 26;   // for NEWROZ / ZAGCHK
    private static final int REW_REG    = 31;   // use $ra as $REW for GERRL

    @Override
    public String getName() {
        return "Kurdish Assembly";
    }

    @Override
    public String getDescription() {
        return "Kurdish themed MIPS32 style instruction set";
    }

    @Override
    protected void populate() {

        /* BASIC ARITH AND LOGIC */

        // ZEBR rd, rs, rt   Add
        instructionList.add(
            new BasicInstruction(
                "zebr $1,$2,$3",
                "Integer add, $1 = $2 + $3",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int result = RegisterFile.getValue(rs) + RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // KEM rd, rs, rt   Subtract
        instructionList.add(
            new BasicInstruction(
                "kem $1,$2,$3",
                "Integer subtract, $1 = $2 - $3",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100010",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int result = RegisterFile.getValue(rs) - RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // JIM rd, rs, rt   Multiply
        instructionList.add(
            new BasicInstruction(
                "jim $1,$2,$3",
                "Integer multiply, $1 = $2 * $3",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 010001",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int result = RegisterFile.getValue(rs) * RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // AN rd, rs, rt   AND
        instructionList.add(
            new BasicInstruction(
                "an $1,$2,$3",
                "Bitwise AND, $1 = $2 AND $3",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100100",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int result = RegisterFile.getValue(rs) & RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // ANOR rd, rs, rt   OR
        instructionList.add(
            new BasicInstruction(
                "anor $1,$2,$3",
                "Bitwise OR, $1 = $2 OR $3",
                BasicInstructionFormat.R_FORMAT,
                "000000 sssss ttttt fffff 00000 100101",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int result = RegisterFile.getValue(rs) | RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // NEK rd, rs   NOT
        instructionList.add(
            new BasicInstruction(
                "nek $1,$2",
                "Bitwise NOT, $1 = NOT $2",
                BasicInstructionFormat.R_FORMAT,
                "000000 00000 sssss fffff 00000 101011",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int result = ~RegisterFile.getValue(rs);
                        RegisterFile.updateRegister(rd, result);
                    }
                }
            )
        );

        // MEMORY
        // BAR rd, offset(rs)
        instructionList.add(
            new BasicInstruction(
                "bar $1,100($2)",
                "Load word, $1 = MEM[0x10010000 + 4*offset]",
                BasicInstructionFormat.I_FORMAT,
                "100011 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rt     = op[0];        // destination register
                        int offset = op[2];        // word index
                        int addr   = 0x10010000 + (offset << 2); // word aligned
                        try {
                            int value = Globals.memory.getWord(addr);
                            RegisterFile.updateRegister(rt, value);
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                }
            )
        );

        // DAN rs, offset(rt)   Store word
        // Same addressing rule as BAR.
        instructionList.add(
            new BasicInstruction(
                "dan $1,100($2)",
                "Store word, MEM[0x10010000 + 4*offset] = $1",
                BasicInstructionFormat.I_FORMAT,
                "101011 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rs     = op[0];       // value source
                        int offset = op[2];       // word index
                        int addr   = 0x10010000 + (offset << 2); // word aligned
                        try {
                            Globals.memory.setWord(addr, RegisterFile.getValue(rs));
                        } catch (AddressErrorException e) {
                            throw new ProcessingException(statement, e);
                        }
                    }
                }
            )
        );


        // BAK rs, rt, label   Branch if equal
        instructionList.add(
            new BasicInstruction(
                "bak $1,$2,label",
                "Branch if equal, if $1 == $2 then branch to label",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "010010 fffff sssss tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rs     = op[0];
                        int rt     = op[1];
                        int target = op[2];   // branch offset from assembler
                        if (RegisterFile.getValue(rs) == RegisterFile.getValue(rt)) {
                            Globals.instructionSet.processBranch(target);
                        }
                    }
                }
            )
        );


        // HELE label   Unconditional jump
        instructionList.add(
            new BasicInstruction(
                "hele label",
                "Unconditional jump to label",
                BasicInstructionFormat.J_FORMAT,
                "000010 ffffffffffffffffffffffffff",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int target = op[0];
                        int newPC = (RegisterFile.getProgramCounter() & 0xF0000000)
                                  | (target << 2);
                        Globals.instructionSet.processJump(newPC);
                    }
                }
            )
        );


        // SLAV rs   print
        instructionList.add(
            new BasicInstruction(
                "slav $1",
                "Print Kurdish style greeting with value in $1",
                BasicInstructionFormat.R_FORMAT,
                "011000 fffff 00000 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rs = op[0];
                        int value = RegisterFile.getValue(rs);
                        SystemIO.printString("Slav: " + value + "\n");
                    }
                }
            )
        );

        // NEWROZ   reset flags
        instructionList.add(
            new BasicInstruction(
                "newroz",
                "Reset $NEWROZ flag register and clear status",
                BasicInstructionFormat.R_FORMAT,
                "011001 00000 00000 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        RegisterFile.updateRegister(NEWROZ_REG, 0);
                    }
                }
            )
        );

        // CEFER rstart, rend   clear range of registers
        instructionList.add(
            new BasicInstruction(
                "cefer $1,$2",
                "Clear registers from $1 to $2 inclusive",
                BasicInstructionFormat.R_FORMAT,
                "011010 fffff sssss 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int start = op[0];
                        int end   = op[1];
                        int lo = Math.min(start, end);
                        int hi = Math.max(start, end);
                        for (int r = lo; r <= hi; r++) {
                            if (r != 0) {
                                RegisterFile.updateRegister(r, 0);
                            }
                        }
                    }
                }
            )
        );

        // ZAGCHK rs, rlow, rhigh   range check into $NEWROZ
        instructionList.add(
            new BasicInstruction(
                "zagchk $1,$2,$3",
                "Set $NEWROZ to 1 if $1 in [$2,$3], else 0",
                BasicInstructionFormat.R_FORMAT,
                "011011 sssss ttttt fffff 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rs   = op[0];
                        int rlow = op[1];
                        int rhigh= op[2];
                        int v    = RegisterFile.getValue(rs);
                        int lo   = RegisterFile.getValue(rlow);
                        int hi   = RegisterFile.getValue(rhigh);
                        int flag = (v >= lo && v <= hi) ? 1 : 0;
                        RegisterFile.updateRegister(NEWROZ_REG, flag);
                    }
                }
            )
        );

        // PESHGT rd, rs, rt   set if greater
        instructionList.add(
            new BasicInstruction(
                "peshgt $1,$2,$3",
                "Set $1 to 1 if $2 > $3, else 0",
                BasicInstructionFormat.R_FORMAT,
                "011100 sssss ttttt fffff 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd = op[0];
                        int rs = op[1];
                        int rt = op[2];
                        int vrs = RegisterFile.getValue(rs);
                        int vrt = RegisterFile.getValue(rt);
                        RegisterFile.updateRegister(rd, vrs > vrt ? 1 : 0);
                    }
                }
            )
        );

        // DOXT rs, rt   swap
        instructionList.add(
            new BasicInstruction(
                "doxt $1,$2",
                "Swap contents of $1 and $2",
                BasicInstructionFormat.R_FORMAT,
                "011101 fffff sssss 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int r1 = op[0];
                        int r2 = op[1];
                        int v1 = RegisterFile.getValue(r1);
                        int v2 = RegisterFile.getValue(r2);
                        RegisterFile.updateRegister(r1, v2);
                        RegisterFile.updateRegister(r2, v1);
                    }
                }
            )
        );

        // MALADR rd, base, index   address = base + index * 4
        instructionList.add(
            new BasicInstruction(
                "maladr $1,$2,$3",
                "Compute address $1 = $2 + $3 * 4",
                BasicInstructionFormat.R_FORMAT,
                "011110 sssss ttttt fffff 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd    = op[0];
                        int base  = op[1];
                        int index = op[2];
                        int addr = RegisterFile.getValue(base) + 4 * RegisterFile.getValue(index);
                        RegisterFile.updateRegister(rd, addr);
                    }
                }
            )
        );

        // GERRL label   jump and link into $REW
        instructionList.add(
            new BasicInstruction(
                "gerrl label",
                "Jump to label and save return address in $REW",
                BasicInstructionFormat.J_FORMAT,
                "011111 ffffffffffffffffffffffffff",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int target = op[0];

                        int pcAfter = RegisterFile.getProgramCounter() + 4;
                        RegisterFile.updateRegister(REW_REG, pcAfter);

                        int newPC = (RegisterFile.getProgramCounter() & 0xF0000000)
                                  | (target << 2);
                        Globals.instructionSet.processJump(newPC);
                    }
                }
            )
        );

        // KURDRR rd, rs, shamt   rotate right
        instructionList.add(
            new BasicInstruction(
                "kurdrr $1,$2,4",
                "Rotate right, $1 = rotr($2, shamt)",
                BasicInstructionFormat.I_FORMAT,
                "100100 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        int[] op = statement.getOperands();
                        int rd    = op[0];
                        int rs    = op[1];
                        int shamt = op[2] & 31;
                        int v = RegisterFile.getValue(rs);
                        int rot = (v >>> shamt) | (v << (32 - shamt));
                        RegisterFile.updateRegister(rd, rot);
                    }
                }
            )
        );

        instructionList.add(
            new BasicInstruction(
                "xalas",
                "Halt program execution",
                BasicInstructionFormat.R_FORMAT,
                "101000 00000 00000 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(ProgramStatement statement) throws ProcessingException {
                        throw new ProcessingException(statement, "Program halted by XALAS");
                    }
                }
            )
        );

    }
}
