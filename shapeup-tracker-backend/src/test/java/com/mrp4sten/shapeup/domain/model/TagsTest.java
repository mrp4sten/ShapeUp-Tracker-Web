package com.mrp4sten.shapeup.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TagsTest {

    @Test
    void cleansAndRemovesRepeats() {
        assertEquals(List.of("api", "tech debt"), Tags.normalize(Arrays.asList(" API ", "", null, "api", "Tech   debt")));
        assertEquals(List.of(), Tags.normalize(null));
    }

    @Test
    void limitsAmountAndLength() {
        List<String> many = IntStream.range(0, 11).mapToObj(i -> "t" + i).toList();

        assertThrows(InvalidDataException.class, () -> Tags.normalize(many));
        assertThrows(InvalidDataException.class, () -> Tags.normalize(List.of("a".repeat(31))));
    }
}
