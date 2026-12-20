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

package software.amazon.awssdk.enhanced.dynamodb.internal.converter.string;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.internal.converter.StringConverter;

public class DefaultStringConverterProviderTest {

    @Test
    void converterFor_whenTypeIsEnum_returnsEnumConverter() {
        StringConverter<Status> converter =
            DefaultStringConverterProvider.create().converterFor(EnhancedType.of(Status.class));

        assertThat(converter).isInstanceOf(EnumStringConverter.class);
        assertThat(converter.fromString("ACTIVE")).isEqualTo(Status.ACTIVE);
    }

    @Test
    void converterFor_whenTypeIsNotSupported_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> DefaultStringConverterProvider.create().converterFor(EnhancedType.of(Object.class)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("No string converter exists for");
    }

    private enum Status {
        ACTIVE,
        INACTIVE
    }
}
