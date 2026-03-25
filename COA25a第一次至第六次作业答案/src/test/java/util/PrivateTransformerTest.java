package util;

import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.assertEquals;

public class PrivateTransformerTest {

    Random random = new Random();

    @Test
    public void intToBinaryTest2() {
        assertEquals("00000000000000000000000000000000", Transformer.intToBinary("0"));
    }

    @Test
    public void intToBinaryTest3() {
        assertEquals("11111111111111111111111111110110", Transformer.intToBinary("-10"));
    }

    @Test
    public void intToBinaryTest4() {
        assertEquals("10000000000000000000000000000000", Transformer.intToBinary(String.valueOf(0x80000000)));
    }

    @Test
    public void intToBinaryRandomTest() {
        for (int i = 0; i < 10000; i++) {
            int number = random.nextInt();
            String numStr = String.valueOf(number);
            String binaryStr = intToBinaryRef(numStr);
            assertEquals(binaryStr, Transformer.intToBinary(numStr));
        }
    }

    @Test
    public void binaryToIntTest2() {
        assertEquals("0", Transformer.binaryToInt("00000000000000000000000000000000"));
    }

    @Test
    public void binaryToIntTest3() {
        assertEquals("-10", Transformer.binaryToInt("11111111111111111111111111110110"));
    }

    @Test
    public void binaryToIntTest4() {
        assertEquals(String.valueOf(0x80000000), Transformer.binaryToInt("10000000000000000000000000000000"));
    }

    @Test
    public void binaryToIntRandomTest() {
        for (int i = 0; i < 10000; i++) {
            int number = random.nextInt();
            String numStr = String.valueOf(number);
            String binaryStr = intToBinaryRef(numStr);
            assertEquals(numStr, Transformer.binaryToInt(binaryStr));
        }
    }

    @Test
    public void decimalToNBCDTest2() {
        assertEquals("11010000000000000000010001010001", Transformer.decimalToNBCD("-451"));
    }

    @Test
    public void decimalToNBCDTest3() {
        assertEquals("11000000000000000000000000000000", Transformer.decimalToNBCD("0"));
    }

    @Test
    public void decimalToNBCDRandomTest() {
        int bound = 10000000;
        for (int i = 0; i < 10000; i++) {
            int number = random.nextInt(bound) * 2 - bound;
            String numStr = String.valueOf(number);
            String NBCDStr = decimalToNBCDRef(numStr);
            assertEquals(NBCDStr, Transformer.decimalToNBCD(numStr));
        }
    }

    @Test
    public void NBCDToDecimalTest2() {
        assertEquals("-451", Transformer.NBCDToDecimal("11010000000000000000010001010001"));
    }

    @Test
    public void NBCDToDecimalTest3() {
        assertEquals("0", Transformer.NBCDToDecimal("11000000000000000000000000000000"));
    }

    @Test
    public void NBCDToDecimalRandomTest() {
        int bound = 10000000;
        for (int i = 0; i < 10000; i++) {
            int number = random.nextInt(bound) * 2 - bound;
            String numStr = String.valueOf(number);
            String NBCDStr = decimalToNBCDRef(numStr);
            assertEquals(numStr, Transformer.NBCDToDecimal(NBCDStr));
        }
    }

    @Test
    public void floatToBinaryTest3() {
        assertEquals("-Inf", Transformer.floatToBinary("-" + Double.MAX_VALUE)); // 对于float来说溢出
    }

    @Test
    public void floatToBinaryTest4() {
        assertEquals("00000000000000000000000000000000", Transformer.floatToBinary("0.0"));
    }

    @Test
    public void floatToBinaryTest5() {
        String result = Transformer.floatToBinary("" + (float) (1.6328125 * Math.pow(2, 20)));
        assertEquals("01001001110100010000000000000000", result);
    }

    @Test
    public void floatToBinaryTest6() {
        String result = Transformer.floatToBinary("-" + (float) (1.6328125 * Math.pow(2, 20)));
        assertEquals("11001001110100010000000000000000", result);
    }

    @Test
    public void floatToBinaryTest7() {
        String result = Transformer.floatToBinary("" + (float) (1.6328125 * Math.pow(2, -20)));
        assertEquals("00110101110100010000000000000000", result);
    }

    @Test
    public void floatToBinaryTest8() {
        String result = Transformer.floatToBinary("-" + (float) (1.6328125 * Math.pow(2, -20)));
        assertEquals("10110101110100010000000000000000", result);
    }

    @Test
    public void floatToBinaryRandomTest() {
        for (int i = 0; i < 10000; i++) {
            float number = random.nextFloat() * 2 - 1;
            String numStr = String.valueOf(number);
            String binaryStr = floatToBinaryRef(numStr);
            assertEquals(binaryStr, Transformer.floatToBinary(numStr));
        }
    }

    @Test
    public void binaryToFloatTest2() {
        assertEquals("-Inf", Transformer.binaryToFloat("11111111100000000000000000000000"));
    }

    @Test
    public void binaryToFloatTest3() {
        assertEquals("+Inf", Transformer.binaryToFloat("01111111100000000000000000000000"));
    }

    @Test
    public void binaryToFloatTest4() {
        assertEquals("0.0", Transformer.binaryToFloat("00000000000000000000000000000000"));
    }

    @Test
    public void binaryToFloatTest5() {
        String result = Transformer.binaryToFloat("01001001110100010000000000000000");
        assertEquals("" + (float) (1.6328125 * Math.pow(2, 20)), result);
    }

    @Test
    public void binaryToFloatTest6() {
        String result = Transformer.binaryToFloat("11001001110100010000000000000000");
        assertEquals("-" + (float) (1.6328125 * Math.pow(2, 20)), result);
    }

    @Test
    public void binaryToFloatTest7() {
        String result = Transformer.binaryToFloat("00110101110100010000000000000000");
        assertEquals("" + (float) (1.6328125 * Math.pow(2, -20)), result);
    }

    @Test
    public void binaryToFloatTest8() {
        String result = Transformer.binaryToFloat("10110101110100010000000000000000");
        assertEquals("-" + (float) (1.6328125 * Math.pow(2, -20)), result);
    }

    @Test
    public void binaryToFloatRandomTest() {
        for (int i = 0; i < 10000; i++) {
            float number = random.nextFloat() * 2 - 1;
            String numStr = String.valueOf(number);
            String binaryStr = floatToBinaryRef(numStr);
            assertEquals(numStr, Transformer.binaryToFloat(binaryStr));
        }
    }


    private String intToBinaryRef(String numStr) {
        int number = Integer.parseInt(numStr);
        StringBuilder binary = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            binary.insert(0, number & 1);
            number = number >>> 1;
        }
        return binary.toString();
    }

    private String floatToBinaryRef(String floatStr) {
        float float_number = Float.parseFloat(floatStr);
        int number = Float.floatToIntBits(float_number);
        String result = intToBinaryRef(Integer.toString(number));
        if (number == 0x7F800000)
            result = "+Inf";
        else if (number == 0xFF800000)
            result = "-Inf";
        return result;
    }

    private String decimalToNBCDRef(String decimal) {
        int number = Integer.parseInt(decimal);
        StringBuilder NBCD = new StringBuilder();
        String index;
        if (number >= 0)
            NBCD.append("1100");
        else {
            NBCD.append("1101");
            number *= (-1);
        }
        while (NBCD.length() < 32) {
            index = intToBinaryRef(String.valueOf(number % 10));
            NBCD.insert(4, index.substring(28));
            number /= 10;
        }
        return NBCD.toString();
    }

}
