package org.uscope.engine.fusion;

public record ExecutionPlan(
        FrontierType frontier,
        LabelStoreType labelStore,
        DominanceMode dominanceMode,
        PruningMode pruningMode,
        ArchiveMode archiveMode,
        AdaptationMode adaptationMode
) {
    public enum FrontierType { PRIORITY_QUEUE }
    public enum LabelStoreType { PER_VERTEX }
    public enum DominanceMode { ARRIVAL_TIME_AWARE }
    public enum PruningMode { EXACT_SAFE, ADAPTIVE }
    public enum ArchiveMode { BEST, TOP_K, PARETO }
    public enum AdaptationMode { NONE, ANYTIME }

    public static ExecutionPlan exact(ArchiveMode archiveMode) {
        return new ExecutionPlan(FrontierType.PRIORITY_QUEUE, LabelStoreType.PER_VERTEX, DominanceMode.ARRIVAL_TIME_AWARE, PruningMode.EXACT_SAFE, archiveMode, AdaptationMode.NONE);
    }

    public static ExecutionPlan adaptive(ArchiveMode archiveMode) {
        return new ExecutionPlan(FrontierType.PRIORITY_QUEUE, LabelStoreType.PER_VERTEX, DominanceMode.ARRIVAL_TIME_AWARE, PruningMode.ADAPTIVE, archiveMode, AdaptationMode.ANYTIME);
    }
}