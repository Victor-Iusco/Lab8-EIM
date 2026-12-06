package ro.pub.cs.systems.eim.lab08.calculatorwebservice;

import org.junit.Test;

import ro.pub.cs.systems.eim.lab08.calculatorwebservice.data.OperationRecord;

import static org.junit.Assert.assertEquals;

public class OperationRecordTest {

    @Test
    public void operationRecord_preservesFields() {
        OperationRecord record = new OperationRecord(1L, "3", "4", "plus", "GET", "7", 123456L);
        assertEquals(1L, record.getId());
        assertEquals("3", record.getOperator1());
        assertEquals("4", record.getOperator2());
        assertEquals("plus", record.getOperation());
        assertEquals("GET", record.getMethod());
        assertEquals("7", record.getResult());
        assertEquals(123456L, record.getTimestamp());
    }
}
