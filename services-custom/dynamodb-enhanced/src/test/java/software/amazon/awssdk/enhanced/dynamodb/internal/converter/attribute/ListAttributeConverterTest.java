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

import java.util.Arrays;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class ListAttributeConverterTest {
    @Test
    public void transformFrom_whenElementIsNull_writesNullAttributeValue() {
        ListAttributeConverter<List<Integer>> converter = ListAttributeConverter.create(IntegerAttributeConverter.create());
        List<Integer> input = Arrays.asList(1, null);

        AttributeValue result = converter.transformFrom(input);

        assertThat(result.l()).containsExactly(AttributeValue.fromN("1"), nullAttributeValue());
        assertThat(converter.transformTo(result)).isEqualTo(input);
    }

    @Test
    public void transformTo_whenElementConverterReadsNullAttributeValue_keepsConvertedValue() {
        ListAttributeConverter<List<OptionalLong>> converter =
            ListAttributeConverter.create(OptionalLongAttributeConverter.create());
        List<OptionalLong> input = Arrays.asList(OptionalLong.of(1L), OptionalLong.empty());

        List<OptionalLong> result = converter.transformTo(converter.transformFrom(input));

        assertThat(result).isEqualTo(input);
    }
}
