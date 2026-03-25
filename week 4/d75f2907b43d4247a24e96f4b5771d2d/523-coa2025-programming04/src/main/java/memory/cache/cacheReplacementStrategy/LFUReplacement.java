package memory.cache.cacheReplacementStrategy;

import memory.cache.Cache;

/**
 * TODO 最近不经常使用算法
 */
public class LFUReplacement implements ReplacementStrategy {

    @Override
    public void hit(int rowNO) {
        Cache.getCache().addVisited(rowNO);
    }

    @Override
    public int replace(int start, int end, char[] addrTag, byte[] input) {
        int rowNO = -1;
        int min = Integer.MAX_VALUE;
        for(int i = start; i < end; i++){
            if(Cache.getCache().getVisited(i) < min){
                min = Cache.getCache().getVisited(i);
                rowNO = i;
            }
        }
        Cache.getCache().update(rowNO, addrTag, input);
        Cache.getCache().resetVisited(rowNO);
        System.out.println(rowNO);

        return rowNO;
    }

}
