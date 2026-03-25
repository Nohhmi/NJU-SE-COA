package util;

import com.sun.org.apache.xpath.internal.operations.Bool;

public class Transformer {

    public static String intToBinary(String numStr) {
        // TODO:
        boolean minus = false;
        if(numStr.charAt(0) == '-'){
            minus = true;
            numStr = numStr.substring(1);
        }
        StringBuilder ret = new StringBuilder();
        long x = 1L << 31;
        System.out.println(x);
        int num = Integer.parseInt((numStr));
        while(x >= 1){
            if(num >= x){
                num -= x;
                ret.append('1');
            }
            else{
                ret.append('0');
            }
            x /= 2;
        }
        if(minus){
            for(int i = 0; i < 32; i++){
                ret.replace(i, i + 1, ret.charAt(i) == '0' ? "1" : "0");
            }
            int carry = 1;
            for(int i = 31; i >= 0; i--){
                int v = ret.charAt(i) - '0' + carry;
                if(v >= 2){
                    carry = 1;
                    ret.replace(i, i + 1, String.valueOf(v - 2));
                }
                else{
                    carry = 0;
                    ret.replace(i, i + 1, String.valueOf(v));
                }
            }
        }
        System.out.println(ret);
        return ret.toString();
    }

    public static String binaryToInt(String binStr) {
        // TODO:
        StringBuilder ret = null;
        int minus = 0;
        if(binStr.charAt(0) == '1'){
            ret = new StringBuilder();
            for(int i = 0; i < 32; i++){
                ret.append(binStr.charAt(i) == '0' ? '1' : '0');
                minus = 1;
            }
        }
        else ret = new StringBuilder(binStr);
        int val = 0;
        int x = 1;
        for(int i = 31; i >= 0; i--){
            val += x * (ret.charAt(i) - '0');
            x *= 2;
        }
        if(minus == 1){
            val = -(val + 1);
        }
        return String.valueOf(val);
    }

    public static String decimalToNBCD(String decimalStr) {
        // TODO:
        String sign = decimalStr.charAt(0) == '-' ? "1101" : "1100";
        StringBuilder nbcd = new StringBuilder();
        if(decimalStr.charAt(0) == '-') decimalStr = decimalStr.substring(1);
        int val = Integer.parseInt(decimalStr);
        int x = 1000000;
        while(x != 0){
            if(val >= x){
                nbcd.append(intToBinary(String.valueOf(val / x)).substring(28));
                val %= x;
            }
            else{
                nbcd.append("0000");
            }
            x /= 10;
        }
        System.out.println(sign + nbcd);
        return sign + nbcd.toString();
    }

    public static String NBCDToDecimal(String NBCDStr) {
        // TODO:
        int sign = NBCDStr.startsWith("1101") ? 1 : 0;
        int x = 0;
        NBCDStr = NBCDStr.substring(4);
        while(!NBCDStr.isEmpty()){
            String digit = NBCDStr.substring(0, 4);
            int t = 8;
            int val_digit = 0;
            for(int i = 0; i < 4; i++){
                val_digit += (digit.charAt(i) - '0') * t;
                t /= 2;
            }
            x = x * 10 + val_digit;
            NBCDStr = NBCDStr.substring(4);
        }
        return String.valueOf(x);
    }

    public static String floatToBinary(String floatStr) {
        // TODO:
        float fl = Float.parseFloat(floatStr);
        if(fl == 0){
            return (floatStr.charAt(0) == '-' ? "1" : "0") + "0000000000000000000000000000000";
        }
        char sign = '0';
        if(fl < 0){
            sign = '1';
            fl = -fl;
        }
        if(fl == Double.MAX_VALUE) return sign == '0' ? "+Inf" : "-Inf";
        int e = 0;
        while(!(1 <= fl && fl < 2)){
            if(fl < 1){
                e--;
                fl *= 2;
            }
            else{
                e++;
                fl /= 2;
            }
            if(e >= 255){
                if(sign == '1'){
                    return "-Inf";
                }
                return "+Inf";
            }
        }
        System.out.println(fl);
        System.out.println(e);
        while(e < -126){
            e++;
            fl /= 2;
        }
        System.out.println(fl);
        System.out.println(e);

        int x = 128;
        e += 127;
        if(fl >= 1) fl -= 1;
        else{
            e--;
        }
        StringBuilder ex = new StringBuilder();
        for(int i = 0; i < 8; i++){
            if(e >= x){
                e -= x;
                ex.append('1');
            }
            else ex.append('0');
            x /= 2;
        }
        float t = 0.5f;
        StringBuilder tail = new StringBuilder();
        for(int i = 0; i < 23; i++){
            if(fl >= t){
                fl -= t;
                tail.append('1');
            }
            else tail.append('0');
            t /= 2;
        }
        return String.valueOf(sign) + ex + tail;
    }

    public static String binaryToFloat(String binStr) {
        // TODO:
        String sign = binStr.substring(0, 1), ex_str = binStr.substring(1, 9), tail_str = binStr.substring(9);
        int e = 0;
        int x = 128;
        for(int i = 0; i < ex_str.length(); i++){
            if(ex_str.charAt(i) == '1') e += x;
            x /= 2;
        }
        int signn = sign.charAt(0) - '0';
        float tail = 0;
        if(e > 0) tail += 1;
        if(e == 0) e++;
        e -= 127;


        float t = 0.5f;
        for(int i = 0; i < tail_str.length(); i++){
            if(tail_str.charAt(i) == '1') tail += t;
            t /= 2;
        }

        System.out.println(tail);
        return String.valueOf((float)(Math.pow(-1, signn)) * (float)(Math.pow(2, e)) * (float)tail);
    }


}
