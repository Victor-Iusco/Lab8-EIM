package ro.pub.cs.systems.eim.lab08.calculatorwebservice

import org.junit.Assert.assertEquals
import org.junit.Test
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationRecord

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun operationRecord_preservesFields() {
        val record = OperationRecord(1L, "3", "4", "plus", "POST", "7", 123456L)
        assertEquals(1L, record.id)
        assertEquals("3", record.operator1)
        assertEquals("4", record.operator2)
        assertEquals("plus", record.operation)
        assertEquals("POST", record.method)
        assertEquals("7", record.result)
        assertEquals(123456L, record.timestamp)
    }
}
