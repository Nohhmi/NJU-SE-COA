package cpu.alu;

import util.DataType;

import javax.xml.crypto.Data;

/**
 * Arithmetic Logic Unit
 * ALU封装类
 */
public class ALU {

    /**
     * 返回两个二进制整数的和
     * dest + src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType add(DataType src, DataType dest) {
        // TODO
        //System.out.println("src:  " + src);
        //System.out.println("dest: " + dest);
        StringBuilder ret = new StringBuilder();
        String a = src.toString(), b = dest.toString();
        int carry = 0;
        for(int i = 31; i >= 0; i--){
            int val = carry + a.charAt(i) - '0' + b.charAt(i) - '0';
            if(val >= 2){
                val -= 2;
                carry = 1;
                ret.append(val);
            }
            else {
                ret.append(val);
                carry = 0;
            }
        }
        return new DataType(ret.reverse().toString());
    }

    DataType one = new DataType("00000000000000000000000000000001");
    /**
     * 返回两个二进制整数的差
     * dest - src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */

    public DataType sub(DataType src, DataType dest) {
        // TODO
        String a = dest.toString(), b = src.toString();
        StringBuilder _b = new StringBuilder();
        for(int i = 0; i < 32; i++){
            if(b.charAt(i) == '0') _b.append('1');
            else _b.append('0');
        }
        _b = new StringBuilder(add(new DataType(_b.toString()),
                new DataType("00000000000000000000000000000001")).toString());
        return add(new DataType(_b.toString()), dest);
    }


    void RightShift(String ret, String y){

    }
    /**
     * 返回两个二进制整数的乘积(结果低位截取后32位)
     * dest * src
     *
     * @param src  32-bits
     * @param dest 32-bits
     * @return 32-bits
     */
    public DataType mul(DataType src, DataType dest) {
        // TODO
        String x = src.toString(), y = dest.toString() + '0';
        String _x = minus(x);
        String ret = "00000000000000000000000000000000";
        System.out.println(_x);
        for(int i = 0; i < 32; i++){
            int c = y.charAt(32) - y.charAt(31);
            System.out.println(c);
            if(c == 1){
                ret = add(new DataType(ret), new DataType(x)).toString();
            }
            else if(c == -1){
                ret = add(new DataType(ret), new DataType(_x)).toString();
            }
            y = ret.charAt(31) + y.substring(0, 32);
            ret = ret.charAt(0) + ret.substring(0, 31);
        }
        return new DataType(y.substring(0, 32));
    }

    DataType remainderReg;

    String minus(String x){
        StringBuilder tmp = new StringBuilder();
        for(int i = 0; i < 32; i++){
            tmp.append(x.charAt(i) == '0' ? "1" : "0");
        }
        return add(new DataType(tmp.toString()), one).toString();
    }

    DataType udiv(String d, String s){
        String rem = "00000000000000000000000000000000";
        for(int i = 0; i <= 32; i++){
            String tmp = sub(new DataType(s), new DataType(rem)).toString();
            char c = '0';
            if(tmp.charAt(0) == '0'){
                rem = tmp;
                c = '1';
            }
            if(i != 32) rem = rem.substring(1) + d.charAt(0);
            d = d.substring(1) + c;
            System.out.println(rem + "  " + d);
        }
        System.out.println(rem + "  " + d);
        remainderReg = new DataType(rem);
        return new DataType(d);
    }
    public DataType div(DataType src, DataType dest) {
        // TODO
        String d = dest.toString(), s = src.toString();
        char sign_d = d.charAt(0), sign_s = s.charAt(0);
        if(s.indexOf('1') == -1)
            throw new ArithmeticException();
        if(sign_d == '1')
            d = minus(d);
        if(sign_s == '1'){
            s = minus(s);
        }
        DataType ret = udiv(d, s);
        if(sign_d == '1')
            remainderReg = new DataType(minus(remainderReg.toString()));
        if(sign_d != sign_s)
            ret = new DataType(minus(ret.toString()));
        return ret;
    }

}
