package cpu.alu;

import org.junit.Test;
import util.DataType;
import util.Transformer;

import java.util.Random;

import static org.junit.Assert.assertEquals;

public class PrivateALUMulTest {

    private final ALU alu = new ALU();
    private DataType src;
    private DataType dest;
    private DataType result;

    @Test
    /**
     * 2^16 = 65536
     */
    public void MulTest2() {
        src = new DataType("00000000000000000000000000000010");
        result = new DataType("00000000000000000000000000000010");
        for (int i = 0; i < 15; i++) {
            result = alu.mul(src, result);
        }
        assertEquals("00000000000000010000000000000000", result.toString());
    }

    @Test
    /**
     * 2347823 * -1234212 = -2897711320476 = 1391604324‬‬-(2^32*675) -> 1391604324
     */
    public void MulTest3() {
        src = new DataType("00000000001000111101001100101111");
        dest = new DataType("11111111111011010010101011011100");
        result = alu.mul(src, dest);
        assertEquals("01010010111100100011001001100100", result.toString());
    }

    @Test
    public void MulTest4() {
        int[] input = {0xffffffff, -3, -2, -1, 0, 1, 2, 4, 5, 0xefffffff};
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < input.length; j++) {
                src = new DataType(Transformer.intToBinary(String.valueOf(input[i])));
                dest = new DataType(Transformer.intToBinary(String.valueOf(input[j])));
                result = alu.mul(src, dest);
                assertEquals(Transformer.intToBinary(String.valueOf(input[i] * input[j])), result.toString());
            }
        }
    }

    @Test
    public void MulRandomTest() {
        Random random = new Random();
        int a, b;
        for (int i = 0; i < 10000; i++) {
            a = random.nextInt();
            b = random.nextInt();
            src = new DataType(Transformer.intToBinary(String.valueOf(a)));
            dest = new DataType(Transformer.intToBinary(String.valueOf(b)));
            result = alu.mul(src, dest);
            assertEquals(Transformer.intToBinary(String.valueOf(a * b)), result.toString());
        }
    }

}
