package cpu.fpu;

import cpu.alu.ALU;
import util.DataType;
import util.IEEE754Float;

/**
 * floating point unit
 * 执行浮点运算的抽象单元
 * 浮点数精度：使用3位保护位进行计算
 */
public class FPU {
    ALU alu = new ALU();
    private final String[][] addCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.NaN, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.NaN, IEEE754Float.NaN},
            {IEEE754Float.NaN, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.NaN, IEEE754Float.NaN}
    };

    private final String[][] subCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.P_ZERO, IEEE754Float.NaN, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.NaN, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.NaN, IEEE754Float.NaN}
    };

    private final String[][] mulCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.N_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.P_ZERO},
            {IEEE754Float.P_ZERO, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.P_ZERO, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_ZERO, IEEE754Float.NaN}
    };

    private final String[][] divCorner = new String[][]{
            {IEEE754Float.P_ZERO, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_ZERO, IEEE754Float.N_ZERO, IEEE754Float.NaN},
            {IEEE754Float.N_ZERO, IEEE754Float.P_ZERO, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.P_INF, IEEE754Float.N_INF, IEEE754Float.NaN},
            {IEEE754Float.N_INF, IEEE754Float.P_INF, IEEE754Float.NaN},
    };

    int exponent(String a){
        int x = 128;
        int val = 0;
        for(int i = 0; i < 8; i++){
            val += (a.charAt(i) - '0') * x;
            x /= 2;
        }
        return val;
    }


    /**
     * compute the float add of (dest + src)
     */
    public DataType add(DataType src, DataType dest) {
        //TODO
        String a = dest.toString();
        String b = src.toString();
        String corner = cornerCheck(addCorner, a, b);

        if(corner != null) return new DataType(corner);

        if(a.startsWith("11111111", 1))
            return new DataType(a);
        if(b.startsWith("11111111", 1))
            return new DataType(b);
        if(a.substring(1).indexOf('1') == -1)
            return new DataType(b);
        if(b.substring(1).indexOf('1') == -1)
            return new DataType(a);


        String sign_a = a.substring(0, 1);
        String sign_b = b.substring(0, 1);
        System.out.println(sign_a);
        String e_a = a.substring(1, 9);
        String e_b = b.substring(1, 9);
        String tail_a = a.substring(9);
        String tail_b = b.substring(9);

        int ea = exponent(e_a);
        int eb = exponent(e_b);

        char ha = ea == 0 ? '0' : '1';
        char hb = eb == 0 ? '0' : '1';

        if(ea == 0){
            ea++;
        }
        if(eb == 0){
            eb++;
        }
        tail_a = ha + tail_a + "000";
        tail_b = hb + tail_b + "000";
        if(ea < eb || (ea == eb && tail_a.compareTo(tail_b) < 0)){
            System.out.println("in");
            String tmp;
            tmp = tail_a; tail_a = tail_b; tail_b = tmp;
            tmp = sign_a; sign_a = sign_b; sign_b = tmp;
            tmp = a; a = b; b = tmp;
            int t;
            t = ea; ea = eb; eb = t;
            char tt;
            tt = ha; ha = hb; hb = tt;
        }
        if(ea > eb){
            tail_b = rightShift(tail_b, ea - eb);
            eb = ea;
        }
        String ret;
        System.out.println(tail_a + " " + tail_b);
        if(sign_a.equals(sign_b)) {
            ret = alu.add(new DataType("00000" + tail_a), new DataType("00000" + tail_b)).toString();
        }
        else{
            ret = alu.sub(new DataType("00000" + tail_b), new DataType("00000" + tail_a)).toString();
        }
        int e_ret = ea;
        System.out.println(ea + " " + tail_a);
        System.out.println(eb + " " + tail_b);
        System.out.println(ret);
        int p = ret.indexOf('1');
        System.out.println(p);
        System.out.println(e_ret);
        if(ret.indexOf('1') == -1) {
            return new DataType("00000000000000000000000000000000");
        }
        while(p < 5 && e_ret <= 255){
            p++;
            ret = rightShift(ret, 1);
            e_ret++;
        }
        if(p > 5 && e_ret == 1)
            e_ret--;
        while(p > 5 && e_ret > 0){
            p--;
            ret = ret.substring(1) + '0';
            e_ret--;
        }
        int x = 128;
        StringBuilder ex = new StringBuilder();
        for(int i = 0; i < 8; i++){
            if(e_ret >= x){
                e_ret -= x;
                ex.append('1');
            }
            else ex.append('0');
            x /= 2;
        }
        return new DataType(round(sign_a.charAt(0), ex.toString(), ret.substring(5)));
    }

    /**
     * compute the float add of (dest - src)
     */
    public DataType sub(DataType src, DataType dest) {
        //TODO
        String a = dest.toString();
        String b = src.toString();
        String corner = cornerCheck(subCorner, a, b);

        if(corner != null) return new DataType(corner);
        if(b.equals("01111111110000000000000000000000")) {
            return src;
        }
        if(a.startsWith("11111111", 1))
            return new DataType(a);
        if(b.startsWith("11111111", 1))
            return new DataType((char)('1' - (b.charAt(0) - '0')) + b.substring(1));
        if(a.substring(1).indexOf('1') == -1)
            return new DataType((char)('1' - (b.charAt(0) - '0')) + b.substring(1));
        if(b.substring(1).indexOf('1') == -1)
            return new DataType(a);


        String sign_a = a.substring(0, 1);
        String sign_b = b.substring(0, 1);
        System.out.println(sign_a);
        String e_a = a.substring(1, 9);
        String e_b = b.substring(1, 9);
        String tail_a = a.substring(9);
        String tail_b = b.substring(9);

        int ea = exponent(e_a);
        int eb = exponent(e_b);

        char ha = ea == 0 ? '0' : '1';
        char hb = eb == 0 ? '0' : '1';

        if(ea == 0){
            ea++;
        }
        if(eb == 0){
            eb++;
        }
        tail_a = ha + tail_a + "000";
        tail_b = hb + tail_b + "000";
        char out = sign_a.charAt(0);
        if(ea < eb || (ea == eb && tail_a.compareTo(tail_b) < 0)){
            System.out.println("in");
            String tmp;
            tmp = tail_a; tail_a = tail_b; tail_b = tmp;
            tmp = sign_a; sign_a = sign_b; sign_b = tmp;
            tmp = a; a = b; b = tmp;
            int t;
            t = ea; ea = eb; eb = t;
            char tt;
            tt = ha; ha = hb; hb = tt;
            out = (char)('1' - (out - '0'));
        }
        if(ea > eb){
            tail_b = rightShift(tail_b, ea - eb);
            eb = ea;
        }
        String ret;
        System.out.println(tail_a + " " + tail_b);
        if(sign_a.equals(sign_b)) {
            ret = alu.sub(new DataType("00000" + tail_b), new DataType("00000" + tail_a)).toString();
        }
        else{
            out = dest.toString().charAt(0);
            ret = alu.add(new DataType("00000" + tail_a), new DataType("00000" + tail_b)).toString();
        }
        int e_ret = ea;
        System.out.println(ea + " " + tail_a);
        System.out.println(eb + " " + tail_b);
        System.out.println(ret);
        int p = ret.indexOf('1');
        System.out.println(p);
        System.out.println(e_ret);
        if(ret.indexOf('1') == -1) {

            return new DataType("00000000000000000000000000000000");
        }
        while(p < 5 && e_ret <= 255){
            p++;
            ret = rightShift(ret, 1);
            e_ret++;
        }
        if(p > 5 && e_ret == 1)
            e_ret--;
        while(p > 5 && e_ret > 0){

            System.out.println("in");
            p--;
            ret = ret.substring(1) + '0';
            e_ret--;
        }
        int x = 128;
        StringBuilder ex = new StringBuilder();
        for(int i = 0; i < 8; i++){
            if(e_ret >= x){
                e_ret -= x;
                ex.append('1');
            }
            else ex.append('0');
            x /= 2;
        }
        return new DataType(round(out, ex.toString(), ret.substring(5)));
    }

    String alumul(String a, String b){
        StringBuilder ret = new StringBuilder("000000000000000000000000000");
        String y = b;
        for(int i = 26; i >= 0; i--){
            if(y.charAt(26) == '1'){
                ret = new StringBuilder(alu.add(new DataType("00000" + ret), new DataType("00000" + a)).toString());
            }
            else ret = new StringBuilder("00000" + ret);
            y = ret.charAt(31) + y.substring(0, 26);
            char c = ret.charAt(4);
            ret = new StringBuilder(ret.substring(5));
            ret = new StringBuilder(c + ret.substring(0, 26));
        }
        return ret + y;
    }

    /**
     * compute the float mul of (dest * src)
     */
    public DataType mul(DataType src,DataType dest){
        //TODO
        String a = dest.toString();
        String b = src.toString();
        System.out.println("a: " + a + "; b: " + b);
        String corner = cornerCheck(mulCorner, a, b);

        if(corner != null) return new DataType(corner);
        String sign_a = a.substring(0, 1);
        String sign_b = b.substring(0, 1);
        String e_a = a.substring(1, 9);
        String e_b = b.substring(1, 9);
        String tail_a = a.substring(9);
        String tail_b = b.substring(9);
        char sign_out = sign_a.equals(sign_b) ? '0' : '1';
        int ea = exponent(e_a);
        int eb = exponent(e_b);
        if(a.equals(IEEE754Float.NaN)) return new DataType(a);
        if(b.equals(IEEE754Float.NaN)) return new DataType(b);
        if(a.startsWith("11111111", 1))
            return new DataType(sign_out + a.substring(1));
        if(b.startsWith("11111111", 1))
            return new DataType(sign_out + b.substring(1));
        if(a.substring(1).indexOf('1') == -1)
            return new DataType(sign_out + a.substring(1));
        if(b.substring(1).indexOf('1') == -1)
            return new DataType(sign_out + b.substring(1));




        char ha = ea == 0 ? '0' : '1';
        char hb = eb == 0 ? '0' : '1';

        if(ea == 0){
            ea++;
        }
        if(eb == 0){
            eb++;
        }
        tail_a = ha + tail_a + "000";
        tail_b = hb + tail_b + "000";
        int e_out = ea + eb + 1 - 127;
        System.out.println(tail_a + " " + tail_b);
        String tail_out = alumul(tail_a, tail_b);
        System.out.println(tail_out + " " + e_out);
        System.out.println(tail_out.length());
        while(tail_out.charAt(0) == '0' && e_out > 0){
            tail_out = tail_out.substring(1) + '0';
            e_out--;
        }
        while(tail_out.indexOf('1') < 27 && e_out < 0){
            tail_out = rightShift(tail_out, 1);
            e_out++;
        }
        if(e_out >= 255){
            return new DataType(sign_out + "1111111100000000000000000000000");
        }
        else if(e_out < 0){
            return new DataType(sign_out + "0000000000000000000000000000000");
        }
        else if(e_out == 0){
            tail_out = rightShift(tail_out, 1);
        }
        int x = 128;
        int e_ret = e_out;
        StringBuilder ex = new StringBuilder();
        for(int i = 0; i < 8; i++){
            if(e_ret >= x){
                e_ret -= x;
                ex.append('1');
            }
            else ex.append('0');
            x /= 2;
        }
        return new DataType(round(sign_out, ex.toString(), tail_out));
    }

    String minus(String a){
        StringBuilder ret = new StringBuilder();
        for(int i = 0;  i < a.length(); i++){
            ret.append(a.charAt(i) == '0' ? '1' : '0');
        }
        return alu.add(new DataType("00000" + ret), new DataType("00000000000000000000000000000001")).toString().substring(5);
    }

    String aludiv(String a, String b){
        String rem = new String(a);
        String ret = "000000000000000000000000000";
        System.out.println("b: " + b);
        String _y = minus(b);
        char first = '0';
        for(int i = 0; i < 27; i++){
            System.out.println(rem + " " + ret);
            String tmp  = alu.add(new DataType("0000" + first + rem), new DataType("00000" + _y)).toString();
            char c = '0';
            System.out.println(tmp);
            if(tmp.charAt(4) == '1'){
                rem = new String(tmp.substring(5));
                c = '1';
            }
            first = rem.charAt(0);
            rem = rem.substring(1) + '0';
            ret = ret.substring(1) + c;
        }
        return ret;
    }

    /**
     * compute the float mul of (dest / src)
     */
    public DataType div(DataType src,DataType dest){
        //TODO
        String a = dest.toString();
        String b = src.toString();
        System.out.println("a: " + a + "; b: " + b);
        String corner = cornerCheck(divCorner, a, b);
        if(corner != null) return new DataType(corner);
        String sign_a = a.substring(0, 1);
        String sign_b = b.substring(0, 1);
        String e_a = a.substring(1, 9);
        String e_b = b.substring(1, 9);
        String tail_a = a.substring(9);
        String tail_b = b.substring(9);
        char sign_out = sign_a.equals(sign_b) ? '0' : '1';
        int ea = exponent(e_a);
        int eb = exponent(e_b);
        if(a.equals(IEEE754Float.NaN)) return new DataType(a);
        if(b.equals(IEEE754Float.NaN)) return new DataType(b);
        if(a.startsWith("11111111", 1))
            return new DataType(sign_out + a.substring(1));
        if(b.startsWith("11111111", 1))
            return new DataType(sign_out + b.substring(1));
        if(a.substring(1).indexOf('1') == -1)
            return new DataType(sign_out + a.substring(1));
        if(b.substring(1).indexOf('1') == -1)
            throw new ArithmeticException();

        char ha = ea == 0 ? '0' : '1';
        char hb = eb == 0 ? '0' : '1';

        if(ea == 0){
            ea++;
        }
        if(eb == 0){
            eb++;
        }
        tail_a = ha + tail_a + "000";
        tail_b = hb + tail_b + "000";
        int e_out = ea - eb + 127;
        String tail_out = aludiv(tail_a, tail_b);
        System.out.println(e_out + " " + tail_out);

        while(tail_out.charAt(0) == '0' && e_out > 0){
            tail_out = tail_out.substring(1) + '0';
            e_out--;
        }
        while(tail_out.indexOf('1') < 27 && e_out < 0){
            tail_out = rightShift(tail_out, 1);
            e_out++;
        }
        if(e_out >= 255){
            return new DataType(sign_out + "1111111100000000000000000000000");
        }
        else if(e_out < 0){
            return new DataType(sign_out + "0000000000000000000000000000000");
        }
        else if(e_out == 0){
            tail_out = rightShift(tail_out, 1);
        }
        int x = 128;
        int e_ret = e_out;
        StringBuilder ex = new StringBuilder();
        for(int i = 0; i < 8; i++){
            if(e_ret >= x){
                e_ret -= x;
                ex.append('1');
            }
            else ex.append('0');
            x /= 2;
        }
        return new DataType(round(sign_out, ex.toString(), tail_out));
    }

    /**
     * check corner cases of mul and div
     *
     * @param cornerMatrix corner cases pre-stored
     * @param oprA first operand (String)
     * @param oprB second operand (String)
     * @return the result of the corner case (String)
     */
    private String cornerCheck(String[][] cornerMatrix, String oprA, String oprB) {
        for (String[] matrix : cornerMatrix) {
            if (oprA.equals(matrix[0]) && oprB.equals(matrix[1])) {
                return matrix[2];
            }
        }
        return null;
    }

    /**
     * right shift a num without considering its sign using its string format
     *
     * @param operand to be moved
     * @param n       moving nums of bits
     * @return after moving
     */
    private String rightShift(String operand, int n) {
        StringBuilder result = new StringBuilder(operand);  //保证位数不变
        boolean sticky = false;
        for (int i = 0; i < n; i++) {
            sticky = sticky || result.toString().endsWith("1");
            result.insert(0, "0");
            result.deleteCharAt(result.length() - 1);
        }
        if (sticky) {
            result.replace(operand.length() - 1, operand.length(), "1");
        }
        return result.substring(0, operand.length());
    }

    /**
     * 对GRS保护位进行舍入
     *
     * @param sign    符号位
     * @param exp     阶码
     * @param sig_grs 带隐藏位和保护位的尾数
     * @return 舍入后的结果
     */
    private String round(char sign, String exp, String sig_grs) {
        int grs = Integer.parseInt(sig_grs.substring(24, 27), 2);
        if ((sig_grs.substring(27).contains("1")) && (grs % 2 == 0)) {
            grs++;
        }
        String sig = sig_grs.substring(0, 24); // 隐藏位+23位
        if (grs > 4) {
            sig = oneAdder(sig);
        } else if (grs == 4 && sig.endsWith("1")) {
            sig = oneAdder(sig);
        }

        if (Integer.parseInt(sig.substring(0, sig.length() - 23), 2) > 1) {
            sig = rightShift(sig, 1);
            exp = oneAdder(exp).substring(1);
        }
        if (exp.equals("11111111")) {
            return sign == '0' ? IEEE754Float.P_INF : IEEE754Float.N_INF;
        }

        return sign + exp + sig.substring(sig.length() - 23);
    }

    /**
     * add one to the operand
     *
     * @param operand the operand
     * @return result after adding, the first position means overflow (not equal to the carry to the next)
     *         and the remains means the result
     */
    private String oneAdder(String operand) {
        int len = operand.length();
        StringBuilder temp = new StringBuilder(operand);
        temp.reverse();
        int[] num = new int[len];
        for (int i = 0; i < len; i++) num[i] = temp.charAt(i) - '0';  //先转化为反转后对应的int数组
        int bit = 0x0;
        int carry = 0x1;
        char[] res = new char[len];
        for (int i = 0; i < len; i++) {
            bit = num[i] ^ carry;
            carry = num[i] & carry;
            res[i] = (char) ('0' + bit);  //显示转化为char
        }
        String result = new StringBuffer(new String(res)).reverse().toString();
        return "" + (result.charAt(0) == operand.charAt(0) ? '0' : '1') + result;  //注意有进位不等于溢出，溢出要另外判断
    }

}
