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
        String s1 = src.toString();
        String s2 = dest.toString();
        int carry = 0;
        StringBuilder s = new StringBuilder();
        for(int i = 31; i >= 0; i--){
            int v = carry + s1.charAt(i) - '0' + s2.charAt(i) - '0';
            if(v >= 2){
                v -= 2;
                s.append(v);
                carry = 1;
            }
            else{
                s.append(v);
                carry = 0;
            }
        }
        return new DataType(s.reverse().toString());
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
        StringBuilder d = new StringBuilder(src.toString());
        String s = dest.toString();
        for(int i = 0; i < 32; i++)
            d.replace(i, i + 1, d.charAt(i) == '0' ? "1" : "0");
        String dt = add(new DataType(d.toString()), one).toString();
        return add(dest, new DataType(dt));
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
        String x = src.toString();
        StringBuilder tmp = new StringBuilder();
        for(int i = 0; i < 32; i++){
            tmp.append(x.charAt(i) == '0' ? "1" : "0");
        }
        DataType _src = add(new DataType(tmp.toString()), one);
        String y = dest.toString() + "0";
        String ret = ("00000000000000000000000000000000");
        int c;
        for(int i = 0; i < 32; i++){
            c = y.charAt(32) - y.charAt(31);
            if(c == 1){
                ret = add(new DataType(ret), src).toString();
            }
            if(c == -1){
                ret = add(new DataType(ret), _src).toString();
            }
            RightShift(ret, y);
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
            DataType suc = sub(new DataType(s), new DataType(rem));
            char c = '0';
            if(suc.toString().charAt(0) == rem.charAt(0)){
                c = '1';
                rem = suc.toString();
            }
            if(i != 32) rem = rem.substring(1) + d.charAt(0);
            d = d.substring(1) + c;
        }
        remainderReg = new DataType(rem);
        return new DataType(d);
    }
    public DataType div(DataType src, DataType dest) {
        // TODO
        String d = dest.toString();
        String s = src.toString();
        remainderReg = new DataType("00000000000000000000000000000000");
        if(s.indexOf('1') == -1)
            throw new ArithmeticException();
        if(d.indexOf('1') == -1)
            return dest;
        boolean neg_d = d.charAt(0) == '1';
        boolean neg_s = s.charAt(0) == '1';
        if(neg_d){
            d = minus(d);
        }
        if(neg_s){
            s = minus(s);
        }
        DataType ret = udiv(d, s);
        if(neg_d != neg_s){
            ret = new DataType(minus(ret.toString()));
        }
        if(neg_d)
            remainderReg = new DataType(minus(remainderReg.toString()));
        return ret;

    }

}
