package kr.sunsetcoast.domain.managementfee

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kr.sunsetcoast.domain.managementfee.entity.ManagementFeeEntity
import kr.sunsetcoast.domain.managementfee.vo.ManagementFeeBasis
import kr.sunsetcoast.domain.reservation.entity.ReservationEntity
import kr.sunsetcoast.domain.room.entity.RoomEntity
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.math.BigDecimal

class ManagementFeeHotWaterTest : FunSpec({
    fun room(type: String): RoomEntity = mock(RoomEntity::class.java).also {
        `when`(it.type).thenReturn(type)
        `when`(it.name).thenReturn(type)
    }

    fun fee(type: String) = ManagementFeeEntity(
        reservation = mock(ReservationEntity::class.java),
        room = room(type),
        basis = ManagementFeeBasis.CHARGED,
        calculatedAmount = BigDecimal(130_000),
    )

    test("풀빌라에 온수 요금을 적어도 지급액은 그대로다") {
        val fee = fee("POOL_VILLA")
        fee.hotWaterAvailable shouldBe true
        fee.changeHotWater(BigDecimal(80_000), " 2박 ")
        fee.hotWaterAmount shouldBe BigDecimal(80_000)
        fee.hotWaterMemo shouldBe "2박"
        fee.payableAmount shouldBe BigDecimal(130_000)
    }

    test("풀빌라가 아니면 온수 요금을 적을 수 없다") {
        val fee = fee("CARAVAN")
        fee.hotWaterAvailable shouldBe false
        shouldThrow<IllegalArgumentException> { fee.changeHotWater(BigDecimal(80_000), null) }
    }

    test("0원 이하는 적을 수 없고, null이면 지운다") {
        val fee = fee("POOL_VILLA")
        shouldThrow<IllegalArgumentException> { fee.changeHotWater(BigDecimal.ZERO, null) }
        fee.changeHotWater(BigDecimal(80_000), "메모")
        fee.changeHotWater(null, null)
        fee.hotWaterAmount shouldBe null
        fee.hotWaterMemo shouldBe null
    }

    test("받음으로 표시하면 고칠 수 없고, 취소하면 고칠 수 있다") {
        val fee = fee("POOL_VILLA")
        shouldThrow<IllegalArgumentException> { fee.markHotWaterReceived(userId = 1) }
        fee.changeHotWater(BigDecimal(80_000), null)
        fee.markHotWaterReceived(userId = 1)
        fee.hotWaterReceived shouldBe true
        fee.hotWaterReceivedBy shouldBe 1L
        shouldThrow<IllegalStateException> { fee.changeHotWater(BigDecimal(160_000), null) }
        fee.unmarkHotWaterReceived()
        fee.changeHotWater(BigDecimal(160_000), null)
        fee.hotWaterAmount shouldBe BigDecimal(160_000)
    }
})
