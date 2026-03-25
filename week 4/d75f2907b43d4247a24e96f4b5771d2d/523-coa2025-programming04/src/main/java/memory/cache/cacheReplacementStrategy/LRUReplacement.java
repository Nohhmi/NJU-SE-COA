package memory.cache.cacheReplacementStrategy;

import memory.cache.Cache;

/**
 * TODO 最近最少用算法
 */
public class LRUReplacement implements ReplacementStrategy {

    @Override
    public void hit(int rowNO) {
        Cache.getCache().setTimeStamp(rowNO);
    }

    @Override
    public int replace(int start, int end, char[] addrTag, byte[] input) {

        int position = -1;
        long min = Long.MAX_VALUE;
        for(int i = start; i < end; i++){
            if(Cache.getCache().getTimeStamp(i) < min){
                position = i;
                min = Cache.getCache().getTimeStamp(i);
            }
        }
        Cache.getCache().update(position, addrTag, input);
        Cache.getCache().setTimeStamp(position);
        return position;
    }

}





























