package cpu.controller;

import cpu.alu.ALU;
import jdk.nashorn.internal.runtime.regexp.joni.ast.StringNode;
import memory.Memory;
import util.DataType;
import util.Transformer;

import java.util.Arrays;

public class Controller {
    // general purpose register
    char[][] GPR = new char[32][32];
    // program counter
    char[] PC = new char[32];
    // instruction register
    char[] IR = new char[32];
    // memory address register
    char[] MAR = new char[32];
    // memory buffer register
    char[] MBR =  new char[32];
    char[] ICC = new char[2];

    // 单例模式
    private static final Controller controller = new Controller();

    private Controller(){
        //规定第0个寄存器为zero寄存器
        GPR[0] = new char[]{'0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0'};
        ICC = new char[]{'0','0'}; // ICC初始化为00
    }

    public static Controller getController(){
        return controller;
    }

    public void reset(){
        PC = new char[32];
        IR = new char[32];
        MAR = new char[32];
        GPR[0] = new char[]{'0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0',
                '0','0','0','0','0','0','0','0'};
        ICC = new char[]{'0','0'}; // ICC初始化为00
        interruptController.reset();
    }

    public InterruptController interruptController = new InterruptController();
    public ALU alu = new ALU();

    public void tick(){
        // TODO
        switch ("" + ICC[0] + ICC[1]){
            case "00":
                getInstruct();
                break;
            case "01":
                findOperand();
                break;
            case "10":
                operate();
                break;
            case "11":
                interrupt();
        }
    }

    public char[] getFromMemory(String pAddr){
        byte[] tmp = Memory.getMemory().read(pAddr,4);
        char[] data = new char[32];
        for(int i = 0;i < tmp.length;i++){
            for (int j = 0;j < 8;j++){
                data[i*8+j] = (char)(((tmp[i] & (int)Math.pow(2,7-j)) > 0 ? 1:0)+'0');
            }
        }
        return data;
    }

    private int getRegister(char[] rs){
        return Integer.valueOf(String.valueOf(rs),2);
    }

    /** 执行取指操作 */
    private void getInstruct(){
        MAR = Arrays.copyOf(PC, 32);
        MBR = getFromMemory(new String(MAR));
        PC = alu.add(new DataType(new String(PC)),
                new DataType("00000000000000000000000000000100"))
                .toString().toCharArray();
        IR = Arrays.copyOf(MBR, 32);
        String opcode = new String(IR).substring(0, 7);
        if(opcode.equals("1101110"))
            ICC = "01".toCharArray();
        else ICC = "10".toCharArray();
        // TODO

    }

    /** 执行间址操作 */
    private void findOperand(){
        // TODO
        String instruction = new String(IR);
        int rs2 = Integer.valueOf(instruction.substring(20, 25), 2);
        MAR = GPR[rs2];
        GPR[rs2] = getFromMemory(new String(MAR));
        ICC = "10".toCharArray();

    }

    /** 执行周期 */
    private void operate(){
        // TODO
        String instruction = new String(IR);
//        int rd = Integer.valueOf(instruction.substring(7, 12), 2);
//        int rs1 = Integer.valueOf(instruction.substring(15, 20), 2);
//        int rs2 = Integer.valueOf(instruction.substring(20, 25), 2);
        String opcode = instruction.substring(0, 7);
//        String immI = Transformer.intToBinary(String.valueOf(Integer.valueOf(instruction.substring(20, 32), 2)));
        if(opcode.equals("1100100")){
            int rd = Integer.parseInt(instruction.substring(7, 12), 2);
            int rs1 = Integer.parseInt(instruction.substring(15, 20), 2);
            String imm = instruction.substring(20, 32);
            GPR[rd] = alu.add(new DataType(new String(GPR[rs1])), new DataType(Transformer.intToBinary(imm))).toString().toCharArray();
        }
        else if(opcode.equals("1100110")){
            int rd = Integer.parseInt(instruction.substring(7, 12), 2);
            int rs1 = Integer.parseInt(instruction.substring(15, 20), 2);
            int rs2 = Integer.parseInt(instruction.substring(20, 25), 2);
            System.out.println(rd + " " + rs1 + " " + rs2);
            GPR[rd] = alu.add(new DataType(new String(GPR[rs1])), new DataType(new String(GPR[rs2]))).toString().toCharArray();
        }
        else if(opcode.equals("1100000")){
            int rd = Integer.parseInt(instruction.substring(7, 12), 2);
            int rs1 = Integer.parseInt(instruction.substring(15, 20), 2);
            String imm = instruction.substring(20, 32);
            GPR[rd] = getFromMemory(alu.add(new DataType(Transformer.intToBinary(imm)), new DataType(new String(GPR[rs1]))).toString());
        }
        else if(opcode.equals("1110110")){
            int rd = Integer.parseInt(instruction.substring(7, 12), 2);
            String imm = instruction.substring(12, 32);
            GPR[rd] = (imm + "000000000000").toCharArray();
        }
        else if(opcode.equals("1110011")){
            int rd = Integer.parseInt(instruction.substring(7, 12), 2);
            int rs1 = Integer.parseInt(instruction.substring(15, 20), 2);
            String imm = instruction.substring(20, 32);
            GPR[1] = PC;
            PC = alu.add(new DataType(new String(GPR[rs1])), new DataType(Transformer.intToBinary(imm))).toString().toCharArray();
        }
        else{
            GPR[1] = alu.sub(new DataType(new String("00000000000000000000000000000100")), new DataType(new String(PC))).toString().toCharArray();
        }
        ICC = (new String(IR).startsWith("1100111") ? "11" : "00").toCharArray();
    }

    /** 执行中断操作 */
    private void interrupt(){
        // TODO
        interruptController.handleInterrupt();
        ICC = "00".toCharArray();
    }

    public class InterruptController{
        // 中断信号：是否发生中断
        public boolean signal;
        public StringBuffer console = new StringBuffer();
        /** 处理中断 */
        public void handleInterrupt(){
            console.append("ecall ");
        }
        public void reset(){
            signal = false;
            console = new StringBuffer();
        }
    }

    // 以下一系列的get方法用于检查寄存器中的内容进行测试，请勿修改

    // 假定代码程序存储在主存起始位置，忽略系统程序空间
    public void loadPC(){
        PC = GPR[0];
    }

    public char[] getRA() {
        //规定第1个寄存器为返回地址寄存器
        return GPR[1];
    }

    public char[] getGPR(int i) {
        return GPR[i];
    }
}
