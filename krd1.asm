        .text
        .globl main

main:
        # Basic arithmetic and logic

        zebr  $t0,$t1,$t2      # t0 = t1 + t2
        kem   $t3,$t0,$t1      # t3 = t0 - t1
        jim   $t4,$t0,$t1      # t4 = t0 * t1

        an    $t5,$t0,$t1      # t5 = t0 AND t1
        anor  $t6,$t0,$t1      # t6 = t0 OR t1
        nek   $t7,$t0          # t7 = NOT t0

        # Memory

        dan   $t0,0($sp)       # MEM[sp + 0] = t0
        bar   $s1,0($sp)       # s1 = MEM[sp + 0]

        # Flags and range check

        newroz                 # clear $NEWROZ (reg 26)

        # s2 is value, s3 is low, s4 is high
        # all zero initially, so s2 in [s3,s4]
        zagchk $s2,$s3,$s4     # sets $NEWROZ to 1

        # Clear a range of registers that does NOT include $sp
        cefer  $t0,$t3         # zero regs 8 through 11

        # Comparisons and swap

        peshgt $s0,$t0,$t1     # s0 = 1 if t0 > t1 else 0
        doxt   $t0,$t1         # swap t0 and t1


        # Address helper


        maladr $s5,$s0,$s1     # s5 = s0 + s1 * 4

        # Branch and jump test

        bak   $t0,$t1,EqualLabel   # since t0 == t1, branch taken

        hele  NotEqualLabel        # safety jump if branch fails

EqualLabel:
        slav  $s1              # print Slav: value of s1
        hele  AfterBranch

NotEqualLabel:
        slav  $t0              # would only run if branch failed

AfterBranch:
        # Function style test with GERRL and KURDRR

        gerrl  Func1           # jump to Func1, save return addr in $ra
        xalas                   # if Func1 ever returned, halt here


# Function that does a rotate and prints

Func1:
        kurdrr $t0,$t7,4       # rotate right t7 by 4 into t0
        slav   $t0             # print result


