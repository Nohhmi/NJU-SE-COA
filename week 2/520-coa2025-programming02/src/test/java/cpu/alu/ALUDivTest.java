package cpu.alu;

import org.junit.Test;
import util.DataType;
import util.Transformer;

import static org.junit.Assert.assertEquals;

public class ALUDivTest {

    private final ALU alu = new ALU();
    private DataType src;
    private DataType dest;
    private DataType result;

    /**
     * 10 / 10 = 1 (0)
     */
    @Test
    public void DivTest1() {
        src = new DataType("00000000000000000000000000001010");
        dest = new DataType("00000000000000000000000000001010");
        result = alu.div(src, dest);
        String quotient = "00000000000000000000000000000001";
        String remainder = "00000000000000000000000000000000";
        assertEquals(quotient, result.toString());
        assertEquals(remainder, alu.remainderReg.toString());
    }

    /**
     * -8 / 2 = -4 (0)
     * 除法算法固有的bug
     */
    @Test
    public void DivSpecialTest() {
        src = new DataType(Transformer.intToBinary("2"));
        dest = new DataType(Transformer.intToBinary("-8"));
        result = alu.div(src, dest);
        String quotient = Transformer.intToBinary("-4");
        String remainder = Transformer.intToBinary("0");
        assertEquals(quotient, result.toString());
        assertEquals(remainder, alu.remainderReg.toString());
    }

    /**
     * 0 / 0  除0异常
     */
    @Test(expected = ArithmeticException.class)
    public void DivExceptionTest1() {
        src = new DataType("00000000000000000000000000000000");
        dest = new DataType("00000000000000000000000000000000");
        result = alu.div(src, dest);
    }
    /**
     * 7 / 2 = 3 (1)
     * 测试：正数除法，带余数
     */
    @Test
    public void DivPosPosWithRemainder() {
        src = new DataType(Transformer.intToBinary("2"));  // 除数
        dest = new DataType(Transformer.intToBinary("7")); // 被除数
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("3");
        String remainder = Transformer.intToBinary("1");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * 8 / -2 = -4 (0)
     * 测试：正数 / 负数
     */
    @Test
    public void DivPosNeg() {
        src = new DataType(Transformer.intToBinary("-2"));
        dest = new DataType(Transformer.intToBinary("8"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("-4");
        String remainder = Transformer.intToBinary("0");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * -8 / -2 = 4 (0)
     * 测试：负数 / 负数 -> 结果应为正
     */
    @Test
    public void DivNegNeg() {
        src = new DataType(Transformer.intToBinary("-2"));
        dest = new DataType(Transformer.intToBinary("-8"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("4");
        String remainder = Transformer.intToBinary("0");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * -7 / 2 = -3 (-1)
     * 测试：负数 / 正数，带余数
     * 关键点：余数符号应与被除数 (-7) 一致，即 -1
     */
    @Test
    public void DivNegPosWithRemainder() {
        src = new DataType(Transformer.intToBinary("2"));
        dest = new DataType(Transformer.intToBinary("-7"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("-3");
        String remainder = Transformer.intToBinary("-1");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * -7 / -2 = 3 (-1)
     * 测试：负数 / 负数，带余数
     * 关键点：商为正(3)，但余数符号跟随被除数(-7)，所以是 -1
     */
    @Test
    public void DivNegNegWithRemainder() {
        src = new DataType(Transformer.intToBinary("-2"));
        dest = new DataType(Transformer.intToBinary("-7"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("3");
        String remainder = Transformer.intToBinary("-1");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * 0 / 5 = 0 (0)
     * 测试：被除数为0
     */
    @Test
    public void DivZeroDividend() {
        src = new DataType(Transformer.intToBinary("5"));
        dest = new DataType(Transformer.intToBinary("0"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("0");
        String remainder = Transformer.intToBinary("0");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * -100 / 1 = -100 (0)
     * 测试：除以1，应当保持原值
     */
    @Test
    public void DivByOne() {
        src = new DataType(Transformer.intToBinary("1"));
        dest = new DataType(Transformer.intToBinary("-100"));
        result = alu.div(src, dest);

        String quotient = Transformer.intToBinary("-100");
        String remainder = Transformer.intToBinary("0");

        assertEquals("Quotient Error", quotient, result.toString());
        assertEquals("Remainder Error", remainder, alu.remainderReg.toString());
    }

    /**
     * MAX_VALUE / 1 = MAX_VALUE
     * 测试：32位最大正整数边界
     */
    @Test
    public void DivMaxInt() {
        // Integer.MAX_VALUE = 2147483647
        String maxStr = Transformer.intToBinary("2147483647");
        src = new DataType(Transformer.intToBinary("1"));
        dest = new DataType(maxStr);
        result = alu.div(src, dest);

        assertEquals("Quotient Error", maxStr, result.toString());
        assertEquals("Remainder Error", Transformer.intToBinary("0"), alu.remainderReg.toString());
    }
}
