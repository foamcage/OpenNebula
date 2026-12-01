package zip.nebula.client.feature.mining.mineshaft.nav;



import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public interface MineshaftPathEvaluator {
   MineshaftPathScore evaluatePath(ShaftPoint shaftPoint, double doubleVal, double doubleVal2, boolean flag, int idx);
}
