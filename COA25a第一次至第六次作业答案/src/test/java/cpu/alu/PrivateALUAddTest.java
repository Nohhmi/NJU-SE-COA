package cpu.alu;

import org.junit.Test;
import util.DataType;
import util.Transformer;

import java.util.Random;

import static org.junit.Assert.assertEquals;

public class PrivateALUAddTest {

    private final ALU alu = new ALU();
    private DataType src;
    private DataType dest;
    private DataType result;

    @Test
    public void AddTest2() {
        int[] input = {0x10000000, -3, -2, -1, 0, 1, 2};
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < input.length; j++) {
                src = new DataType(Transformer.intToBinary(String.valueOf(input[i])));
                dest = new DataType(Transformer.intToBinary(String.valueOf(input[j])));
                result = alu.add(src, dest);
                assertEquals(Transformer.intToBinary(String.valueOf(input[i] + input[j])), result.toString());
            }
        }
    }

    @Test
    public void AddRandomTest() {
        Random random = new Random();
        int a, b;
        for (int i = 0; i < 10000; i++) {
            a = random.nextInt();
            b = random.nextInt();
            src = new DataType(Transformer.intToBinary(String.valueOf(a)));
            dest = new DataType(Transformer.intToBinary(String.valueOf(b)));
            result = alu.add(src, dest);
            assertEquals(Transformer.intToBinary(String.valueOf(a + b)), result.toString());
        }
    }

}
