package zip.nebula.client.network.http;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.List;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Deferred;
import kotlinx.coroutines.SupervisorKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.network.dto.feature.ChangelogResponse;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.network.telemetry.LocalStatisticsStore;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class NebulaDashboardApiClient {
    public static final NebulaDashboardApiClient INSTANCE = new NebulaDashboardApiClient();
    public static final Duration duration = Duration.ofMinutes(2L);
    public static final Cache entryCache = Caffeine.newBuilder().maximumSize(8L).expireAfterWrite(duration).build();
    public static final Cache secondaryEntryCache = Caffeine.newBuilder().maximumSize(8L).expireAfterWrite(duration).build();
    public static final Cache altEntryCache = Caffeine.newBuilder().maximumSize(1L).expireAfterWrite(duration).build();

    public static final ProfileChangelog resolveEntry(ChangelogResponse changelogResponse) {
        String id = changelogResponse.getId();
        String version = changelogResponse.getVersion();
        String rawTitle = changelogResponse.getTitle();
        String title = rawTitle != null && !StringsKt.isBlank(rawTitle)
            ? rawTitle
            : "NebulaClient " + version;

        String rawDescription = changelogResponse.getDescription();
        String description = rawDescription != null && !StringsKt.isBlank(rawDescription)
            ? rawDescription
            : null;

        String content = changelogResponse.getContent();
        if (content == null) {
            content = "";
        }

        String publishedAt = changelogResponse.getPublishedAt();
        if (publishedAt == null) {
            publishedAt = changelogResponse.getCreatedAt();
        }

        return new ProfileChangelog(id, version, title, description, content, publishedAt);
    }

    public static final String resolveText(
        NebulaDashboardApiClient nebulaDashboardApiClient,
        Throwable ex,
        String str
    ) {
        return nebulaDashboardApiClient.resolveText(ex, str);
    }

    public static final Object executeAsync(
        NebulaDashboardApiClient nebulaDashboardApiClient,
        Continuation continuation
    ) {
        return nebulaDashboardApiClient.executeAsync(continuation);
    }

    private String resolveText(Throwable ex, String str) {
        String message = ex.getMessage();
        if (message != null && !StringsKt.isBlank(message)) {
            return "Could not load " + str + ": " + message;
        }
        return "Could not load " + str;
    }

    @SuppressWarnings("unchecked")
    private Object executeAsyncAlt(String str, Continuation continuation) {
        Statistics stats = LocalStatisticsStore.INSTANCE.getSnapshot();
        if (str != null) {
            entryCache.put(str, stats);
        }
        return stats;
    }

    public static final Object executeAsync(
        NebulaDashboardApiClient nebulaDashboardApiClient,
        String str,
        Continuation continuation
    ) {
        return nebulaDashboardApiClient.executeAsyncAlt(str, continuation);
    }

    @SuppressWarnings("unchecked")
    private Object executeAsyncSecondary(String str, Continuation continuation) {
        ProfileLeaderboardSummary summary = LocalStatisticsStore.INSTANCE.getLeaderboardSummary();
        if (str != null) {
            secondaryEntryCache.put(str, summary);
        }
        return summary;
    }

    public final Object executeAsyncExtra(boolean flag, Continuation continuation) {
        return SupervisorKt.supervisorScope(new StatisticsTask(flag, null), continuation);
    }

    public final void setLatest(String str) {
        entryCache.invalidate(str);
        secondaryEntryCache.invalidate(str);
        altEntryCache.invalidate("latest");
    }

    public static final boolean canHandleChangelogResponse(ChangelogResponse changelogResponse) {
        if (!changelogResponse.isPublished()) {
            return false;
        }
        CharSequence content = changelogResponse.getContent();
        return content != null && !StringsKt.isBlank(content);
    }

    @SuppressWarnings("unchecked")
    private Object executeAsync(Continuation continuation) {
        List<ProfileChangelog> changelogs = LocalStatisticsStore.INSTANCE.getChangelogs();
        altEntryCache.put("latest", changelogs);
        return changelogs;
    }

    public static final Object executeAsyncSecondary(
        NebulaDashboardApiClient nebulaDashboardApiClient,
        String str,
        Continuation continuation
    ) {
        return nebulaDashboardApiClient.executeAsyncSecondary(str, continuation);
    }

    public static final class StatisticsTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public int label;
        public Object receiver;
        public final boolean enabled;

        public StatisticsTask(boolean enabled2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StatisticsTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope scope = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            String labelKey;
            Deferred statsDeferred;
            Deferred leaderboardDeferred;
            Deferred changelogsDeferred;
            Object statsResult = null;
            Object leaderboardResult = null;
            Object awaitedBox;

            if (this.label == 0) {
                ResultKt.throwOnFailure(obj);
                labelKey = NebulaClient.INSTANCE.getUserProfile().getLabel();
                if (this.enabled) {
                    NebulaDashboardApiClient.INSTANCE.setLatest(labelKey);
                }
                statsDeferred = CoroutineUtils.async(scope, new AltAsyncTask(labelKey, null));
                leaderboardDeferred = CoroutineUtils.async(scope, new AsyncTask(labelKey, null));
                changelogsDeferred = CoroutineUtils.async(scope, new SecondaryAsyncTask(null));
                this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                this.state = SpillingKt.nullOutSpilledVariable(labelKey);
                this.secondaryState = SpillingKt.nullOutSpilledVariable(statsDeferred);
                this.altState = leaderboardDeferred;
                this.fallbackState = changelogsDeferred;
                this.label = 1;
                awaitedBox = statsDeferred.await(this);
                if (awaitedBox == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } else if (this.label == 1) {
                changelogsDeferred = (Deferred) this.fallbackState;
                leaderboardDeferred = (Deferred) this.altState;
                statsDeferred = (Deferred) this.secondaryState;
                labelKey = (String) this.state;
                ResultKt.throwOnFailure(obj);
                awaitedBox = obj;
            } else if (this.label == 2) {
                statsResult = this.extraState;
                changelogsDeferred = (Deferred) this.fallbackState;
                leaderboardDeferred = (Deferred) this.altState;
                statsDeferred = (Deferred) this.secondaryState;
                labelKey = (String) this.state;
                ResultKt.throwOnFailure(obj);
                awaitedBox = obj;
            } else if (this.label == 3) {
                leaderboardResult = this.auxState;
                statsResult = this.extraState;
                ResultKt.throwOnFailure(obj);
                Object changelogsResult = KotlinReflectBridge.Result_unbox_impl((Result) obj);
                return buildDashboardData(statsResult, leaderboardResult, changelogsResult);
            } else {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (this.label <= 1) {
                statsResult = KotlinReflectBridge.Result_unbox_impl((Result) awaitedBox);
                this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                this.state = SpillingKt.nullOutSpilledVariable(labelKey);
                this.secondaryState = SpillingKt.nullOutSpilledVariable(statsDeferred);
                this.altState = SpillingKt.nullOutSpilledVariable(leaderboardDeferred);
                this.fallbackState = changelogsDeferred;
                this.extraState = statsResult;
                this.label = 2;
                awaitedBox = leaderboardDeferred.await(this);
                if (awaitedBox == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }

            leaderboardResult = KotlinReflectBridge.Result_unbox_impl((Result) awaitedBox);
            this.receiver = SpillingKt.nullOutSpilledVariable(scope);
            this.state = SpillingKt.nullOutSpilledVariable(labelKey);
            this.secondaryState = SpillingKt.nullOutSpilledVariable(statsDeferred);
            this.altState = SpillingKt.nullOutSpilledVariable(leaderboardDeferred);
            this.fallbackState = SpillingKt.nullOutSpilledVariable(changelogsDeferred);
            this.extraState = statsResult;
            this.auxState = leaderboardResult;
            this.label = 3;
            awaitedBox = changelogsDeferred.await(this);
            if (awaitedBox == coroutineSuspended) {
                return coroutineSuspended;
            }

            Object changelogsResult = KotlinReflectBridge.Result_unbox_impl((Result) awaitedBox);
            return buildDashboardData(statsResult, leaderboardResult, changelogsResult);
        }

        @SuppressWarnings("unchecked")
        private static ProfileDashboardData buildDashboardData(
            Object statsResult,
            Object leaderboardResult,
            Object changelogsResult
        ) {
            Statistics statistics = (Statistics) (KotlinResultUtils.isFailure(statsResult) ? null : statsResult);
            ProfileLeaderboardSummary leaderboard = (ProfileLeaderboardSummary) (
                KotlinResultUtils.isFailure(leaderboardResult) ? null : leaderboardResult
            );
            List changelogs = (List) (
                KotlinResultUtils.isFailure(changelogsResult) ? CollectionsKt.emptyList() : changelogsResult
            );

            List errors = CollectionsKt.createListBuilder();
            appendFailureMessage(errors, statsResult, "statistics");
            appendFailureMessage(errors, leaderboardResult, "leaderboard");
            appendFailureMessage(errors, changelogsResult, "changelogs");
            return new ProfileDashboardData(statistics, leaderboard, changelogs, CollectionsKt.build(errors));
        }

        @SuppressWarnings("unchecked")
        private static void appendFailureMessage(List errors, Object resultObj, String sectionName) {
            Throwable ex = KotlinResultUtils.exceptionOrNull(resultObj);
            if (ex != null) {
                errors.add(NebulaDashboardApiClient.resolveText(NebulaDashboardApiClient.INSTANCE, ex, sectionName));
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            StatisticsTask statisticsTask = new StatisticsTask(this.enabled, continuation);
            statisticsTask.receiver = obj;
            return statisticsTask;
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public Object state;
            public int label;
            public Object receiver;
            public final String text;

            public AsyncTask(String text2, Continuation continuation) {
                super(2, continuation);
                this.text = text2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                try {
                    Object res;
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.state = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.label = 1;
                            res = NebulaDashboardApiClient.executeAsyncSecondary(
                                NebulaDashboardApiClient.INSTANCE, this.text, this
                            );
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            res = obj;
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return KotlinStdlib.resultBox(KotlinResultUtils.of((ProfileLeaderboardSummary) res));
                } catch (Throwable ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Failed to load dashboard leaderboard", ex);
                    return KotlinStdlib.resultBox(KotlinResultUtils.of(ResultKt.createFailure(ex)));
                }
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                AsyncTask asyncTask = new AsyncTask(this.text, continuation);
                asyncTask.receiver = obj;
                return asyncTask;
            }
        }

        public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public Object state;
            public int label;
            public Object receiver;

            public SecondaryAsyncTask(Continuation continuation) {
                super(2, continuation);
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                try {
                    Object res;
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.state = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.label = 1;
                            res = NebulaDashboardApiClient.executeAsync(NebulaDashboardApiClient.INSTANCE, this);
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            res = obj;
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return KotlinStdlib.resultBox(KotlinResultUtils.of((List) res));
                } catch (Throwable ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Failed to load dashboard changelogs", ex);
                    return KotlinStdlib.resultBox(KotlinResultUtils.of(ResultKt.createFailure(ex)));
                }
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                SecondaryAsyncTask secondaryAsyncTask = new SecondaryAsyncTask(continuation);
                secondaryAsyncTask.receiver = obj;
                return secondaryAsyncTask;
            }
        }

        public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public Object state;
            public int label;
            public Object receiver;
            public final String text;

            public AltAsyncTask(String text2, Continuation continuation) {
                super(2, continuation);
                this.text = text2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                CoroutineScope receiver2 = (CoroutineScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                try {
                    Object res;
                    switch (this.label) {
                        case 0:
                            ResultKt.throwOnFailure(obj);
                            this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.state = SpillingKt.nullOutSpilledVariable(receiver2);
                            this.label = 1;
                            res = NebulaDashboardApiClient.executeAsync(
                                NebulaDashboardApiClient.INSTANCE, this.text, this
                            );
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            break;
                        case 1:
                            ResultKt.throwOnFailure(obj);
                            res = obj;
                            break;
                        default:
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    return KotlinStdlib.resultBox(KotlinResultUtils.of((Statistics) res));
                } catch (Throwable ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Failed to load dashboard statistics", ex);
                    return KotlinStdlib.resultBox(KotlinResultUtils.of(ResultKt.createFailure(ex)));
                }
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((AltAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                AltAsyncTask altAsyncTask = new AltAsyncTask(this.text, continuation);
                altAsyncTask.receiver = obj;
                return altAsyncTask;
            }
        }
    }

    public static final class AsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object deferredState;
        public Object pendingState;
        public Object result;
        public final NebulaDashboardApiClient this$0;
        public int count;

        public AsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return NebulaDashboardApiClient.executeAsync(this.this$0, this);
        }
    }

    public static final class SecondaryAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object deferredState;
        public Object pendingState;
        public Object cachedState;
        public Object result;
        public final NebulaDashboardApiClient this$0;
        public int count;

        public SecondaryAsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return NebulaDashboardApiClient.executeAsync(this.this$0, null, this);
        }
    }

    public static final class AltAsyncContinuation extends ContinuationImpl {
        public Object state;
        public Object secondaryState;
        public Object altState;
        public Object fallbackState;
        public Object extraState;
        public Object auxState;
        public Object extendedState;
        public Object deferredState;
        public Object pendingState;
        public Object cachedState;
        public Object result;
        public final NebulaDashboardApiClient this$0;
        public int count;

        public AltAsyncContinuation(NebulaDashboardApiClient this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.count |= Integer.MIN_VALUE;
            return NebulaDashboardApiClient.executeAsyncSecondary(this.this$0, null, this);
        }
    }
}
