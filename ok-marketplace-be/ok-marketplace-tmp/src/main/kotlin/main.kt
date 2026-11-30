import kotlinx.coroutines.delay
import ru.otus.otuskotlin.marketplace.api.log1.mapper.toLog
import ru.otus.otuskotlin.marketplace.common.MkplContext
import ru.otus.otuskotlin.marketplace.common.models.MkplAd
import ru.otus.otuskotlin.marketplace.common.models.MkplAdLock
import ru.otus.otuskotlin.marketplace.common.models.MkplAdPermissionClient
import ru.otus.otuskotlin.marketplace.common.models.MkplCommand
import ru.otus.otuskotlin.marketplace.common.models.MkplDealSide
import ru.otus.otuskotlin.marketplace.common.models.MkplError
import ru.otus.otuskotlin.marketplace.common.models.MkplRequestId
import ru.otus.otuskotlin.marketplace.common.models.MkplState
import ru.otus.otuskotlin.marketplace.common.models.MkplUserId
import ru.otus.otuskotlin.marketplace.common.models.MkplVisibility
import ru.otus.otuskotlin.marketplace.common.models.MkplWorkMode
import ru.otus.otuskotlin.marketplace.logging.common.IMpLogWrapper
import ru.otus.otuskotlin.marketplace.logging.common.LogLevel
import ru.otus.otuskotlin.marketplace.logging.common.MpLoggerProvider
import ru.otus.otuskotlin.marketplace.logging.jvm.mpLoggerLogback
import kotlin.reflect.KClass
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

private val clazz: KClass<*> = ::main::class
suspend fun main() {
    val provider = MpLoggerProvider { mpLoggerLogback(it) }
    val logger: IMpLogWrapper = provider.logger(clazz.simpleName ?: "(unknown)")
    while (true) {
        val ctx = MkplContext(
            command = MkplCommand.CREATE,
            state = MkplState.RUNNING,
            workMode = MkplWorkMode.STUB,
            timeStart = Clock.System.now(),
            requestId = MkplRequestId("tmp-request"),
            adRequest = MkplAd(
                title = "tmp title",
                description = "tmp desc",
                adType = MkplDealSide.DEMAND,
                visibility = MkplVisibility.VISIBLE_PUBLIC,
            ),
            adResponse = MkplAd(
                title = "tmp title",
                description = "tmp desc",
                adType = MkplDealSide.DEMAND,
                visibility = MkplVisibility.VISIBLE_PUBLIC,
                ownerId = MkplUserId("tmp-user-id"),
                lock = MkplAdLock("tmp-lock"),
                permissionsClient = mutableSetOf(MkplAdPermissionClient.READ, MkplAdPermissionClient.UPDATE),
            ),
            errors = mutableListOf(
                MkplError(
                    code = "tmp-error",
                    group = "tmp",
                    field = "none",
                    message = "tmp error message",
                    level = LogLevel.INFO,
                    exception = Exception("some exception"),
                ),
            )
        )
        logger.info(
            msg = "tmp log string",
            data = ctx.toLog("tmp-app-logg"),
        )
        delay(500.milliseconds)
    }
}
