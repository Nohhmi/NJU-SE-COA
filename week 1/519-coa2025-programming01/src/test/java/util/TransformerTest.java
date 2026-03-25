package util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TransformerTest {

    @Test
    public void intToBinaryTest1() {
        assertEquals("00000000000000000000000000000001", Transformer.intToBinary("1"));
    }

    @Test
    public void binaryToIntTest1() {
        assertEquals("-2", Transformer.binaryToInt("11111111111111111111111111111110"));
    }

    @Test
    public void decimalToNBCDTest1() {
        assertEquals("11010000000000000000000000010000", Transformer.decimalToNBCD("-10"));
    }

    @Test
    public void NBCDToDecimalTest1() {
        assertEquals("10", Transformer.NBCDToDecimal("11000000000000000000000000010000"));
    }

    @Test
    public void floatToBinaryTest1() {
        assertEquals("00000000001000000000000000000000", Transformer.floatToBinary(String.valueOf(Math.pow(2, -128))));
    }

    @Test
    public void floatToBinaryTest2() {
        assertEquals("+Inf", Transformer.floatToBinary("" + Double.MAX_VALUE)); // 对于float来说溢出
    }

    @Test
    public void binaryToFloatTest1() {

        assertEquals(String.valueOf((float) Math.pow(2, -127)), Transformer.binaryToFloat("00000000010000000000000000000000"));
    }

    @Test
    public void binaryToFloatTest_General() {
        // Case: 1.0
        // 验证标准转换
        assertEquals("1.0", Transformer.binaryToFloat("00111111100000000000000000000000"));

        // Case: -0.15625 (即 -5/32)
        // -1.25 * 2^-3 -> Exp = -3 + 127 = 124 (01111100), Mantissa = .25 (010...)
        String expected = String.valueOf(-0.15625f);
        assertEquals(expected, Transformer.binaryToFloat("10111110001000000000000000000000"));

        // Case: 极小非规格化数 (验证精度是否丢失)
        // 这是一个只在最后一位有值的非规格化数
        String minValStr = String.valueOf(Float.MIN_VALUE);
        assertEquals(minValStr, Transformer.binaryToFloat("00000000000000000000000000000001"));
    }
    @Test
    public void binaryToFloatTest_MaxDenormal() {
        // 最大的非规格化数：指数全0，尾数全1
        String binary = "00000000011111111111111111111111";

        // 预期值：最小规格化数 - 最小精度单位
        float maxDenorm = Float.MIN_NORMAL - Float.MIN_VALUE;

        assertEquals(String.valueOf(maxDenorm), Transformer.binaryToFloat(binary));
    }
    @Test
    public void floatToBinaryTest_Basic() {
        // Case: 0.0
        // 符号位0，指数0，尾数0
        assertEquals("00000000000000000000000000000000", Transformer.floatToBinary("0.0"));

        // Case: -0.0 (IEEE 754 区分正负零)
        // 符号位1，指数0，尾数0
        assertEquals("10000000000000000000000000000000", Transformer.floatToBinary("-0.0"));

        // Case: 1.0
        // 1.0 = 1.0 * 2^0 -> Exp = 0 + 127 = 127 (01111111)
        assertEquals("00111111100000000000000000000000", Transformer.floatToBinary("1.0"));

        // Case: -2.5
        // -2.5 = -1.25 * 2^1 -> Exp = 1 + 127 = 128 (10000000), Mantissa = 0.25 (010...)
        assertEquals("11000000001000000000000000000000", Transformer.floatToBinary("-2.5"));
    }
    @Test
    public void floatToBinaryTest_Boundaries() {
        // Case: 最大规格化正数 (Float.MAX_VALUE)
        // 约为 3.4028235E38
        // 指数 254 (11111110), 尾数全 1
        assertEquals("01111111011111111111111111111111", Transformer.floatToBinary(String.valueOf(Float.MAX_VALUE)));

        // Case: 最小非规格化正数 (Float.MIN_VALUE, 也就是 2^-149)
        // 指数全 0, 尾数最后一位为 1
        assertEquals("00000000000000000000000000000001", Transformer.floatToBinary(String.valueOf(Float.MIN_VALUE)));
    }
}
