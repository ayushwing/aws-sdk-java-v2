/*
 * Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * You may not use this file except in compliance with the License.
 * A copy of the License is located at
 *
 *  http://aws.amazon.com/apache2.0
 *
 * or in the "license" file accompanying this file. This file is distributed
 * on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing
 * permissions and limitations under the License.
 */

package software.amazon.awssdk.enhanced.dynamodb.internal.converter.attribute;

import static org.assertj.core.api.Assertions.assertThat;
import static software.amazon.awssdk.enhanced.dynamodb.internal.AttributeValues.nullAttributeValue;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.internal.converter.string.StringStringConverter;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class MapAttributeConverterTest {
    @Test
    public void transformFrom_whenValueIsNull_writesNullAttributeValue() {
        MapAttributeConverter<Map<String, Integer>> converter =
            MapAttributeConverter.mapConverter(StringStringConverter.create(), IntegerAttributeConverter.create());
        Map<String, Integer> input = new LinkedHashMap<>();
        input.put("one", 1);
        input.put("two", null);

        AttributeValue result = converter.transformFrom(input);

        assertThat(result.m()).containsEntry("one", AttributeValue.fromN("1"))
                              .containsEntry("two", nullAttributeValue());
        assertThat(converter.transformTo(result)).isEqualTo(input);
    }

    @Test
    public void transformTo_whenValueConverterReadsNullAttributeValue_keepsConvertedValue() {
        MapAttributeConverter<Map<String, OptionalInt>> converter =
            MapAttributeConverter.mapConverter(StringStringConverter.create(), OptionalIntAttributeConverter.create());
        Map<String, OptionalInt> input = new LinkedHashMap<>();
        input.put("one", OptionalInt.of(1));
        input.put("two", OptionalInt.empty());

        Map<String, OptionalInt> result = converter.transformTo(converter.transformFrom(input));

        assertThat(result).isEqualTo(input);
    }
}
