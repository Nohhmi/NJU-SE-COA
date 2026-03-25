package memory.disk;

import java.util.ArrayList;
import java.util.Arrays;

public class Scheduler {

    /**
     * 先来先服务算法
     *
     * @param start   磁头初始位置
     * @param request 请求访问的磁道号
     * @return 平均寻道长度
     */
    public double FCFS(int start, int[] request) {
        //TODO
        double ret = 0;
        for(int req: request){
            ret += Math.abs(req - start);
            start = req;
        }
        return ret / request.length;
    }

    /**
     * 最短寻道时间优先算法
     *
     * @param start   磁头初始位置
     * @param request 请求访问的磁道号
     * @return 平均寻道长度
     */
    public double SSTF(int start, int[] request) {
        //TODO
        double ret = 0;
        int[] arr = new int[request.length];
        Arrays.fill(arr, 0);
        int len = request.length;
        for(int i = 0; i < len; i++){
            int choose = 0;
            int MIN = 10005;
            for(int j = 0; j < len; j++){
                if(arr[j] == 1) continue;
                if(Math.abs(request[j] - start) < MIN){
                    choose = j;
                    MIN = Math.abs(request[j] - start);
                }
            }
            arr[choose] = 1;
            ret += MIN;
            start = request[choose];
        }
        return ret / len;
    }

    /**
     * 扫描算法
     *
     * @param start     磁头初始位置
     * @param request   请求访问的磁道号
     * @param direction 磁头初始移动方向，true表示磁道号增大的方向，false表示磁道号减小的方向
     * @return 平均寻道长度
     */
    public double SCAN(int start, int[] request, boolean direction) {
        //TODO
        double ret = 0;
        int MAX = Arrays.stream(request).max().getAsInt(),
                MIN = Arrays.stream(request).min().getAsInt();
        if(direction){
            if(MIN >= start){
                ret += MAX - start;
            }
            else {
                ret += (255 - start);
                ret += (255 - MIN);
            }
        }
        else{
            if(MAX <= start){
                ret += start - MIN;
            }
            else{
                ret += start;
                ret += MAX;
            }
        }
        return ret / request.length;
    }

    /**
     * C-SCAN算法：默认磁头向磁道号增大方向移动
     *
     * @param start     磁头初始位置
     * @param request   请求访问的磁道号
     * @return 平均寻道长度
     */
    public double CSCAN(int start,int[] request){
        //TODO
        double ret = 0;
        int MAX = -1;
        for(int req: request){
            if(req > MAX && req <= start){
                MAX = req;
            }
        }
        ret = 255 - start + MAX + 255;
        return ret / request.length;
    }

    /**
     * LOOK算法
     *
     * @param start     磁头初始位置
     * @param request   请求访问的磁道号
     * @param direction 磁头初始移动方向，true表示磁道号增大的方向，false表示磁道号减小的方向
     * @return 平均寻道长度
     */
    public double LOOK(int start,int[] request,boolean direction){
        //TODO
        double ret = 0;
        int MAX = Arrays.stream(request).max().getAsInt(),
                MIN = Arrays.stream(request).min().getAsInt();
        if(direction){
            if(MIN >= start){
                ret += MAX - start;
            }
            else{
                ret += MAX - start + MAX - MIN;
            }
        }
        else{
            if(MAX <= start){
                ret += start - MIN;
            }
            else {
                ret += start - MIN + MAX - MIN;
            }
        }
        return ret / request.length;
    }

    /**
     * C-LOOK算法：默认磁头向磁道号增大方向移动
     *
     * @param start     磁头初始位置
     * @param request   请求访问的磁道号
     * @return 平均寻道长度
     */
    public double CLOOK(int start,int[] request){
        //TODO
        double ret = 0;
        int MID = -1;
        int MAX = Arrays.stream(request).max().getAsInt(),
                MIN = Arrays.stream(request).min().getAsInt();
        for(int req: request){
            if(req > MID && req <= start){
                MID = req;
            }
        }
        ret = MAX - start + MAX - MIN + MID - MIN;
        return ret / request.length;
    }

}
