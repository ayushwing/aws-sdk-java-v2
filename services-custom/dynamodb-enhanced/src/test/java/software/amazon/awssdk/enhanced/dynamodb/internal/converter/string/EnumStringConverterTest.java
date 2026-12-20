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

public class EnumStringConverterTest {

    @Test
    void toString_whenEnumOverridesToString_usesToString() {
        EnumStringConverter<Color> converter = EnumStringConverter.create(Color.class);

        assertThat(converter.toString(Color.DARK_BLUE)).isEqualTo("dark-blue");
    }

    @Test
    void fromString_whenValueMatchesToString_returnsEnum() {
        EnumStringConverter<Color> converter = EnumStringConverter.create(Color.class);

        assertThat(converter.fromString("dark-blue")).isEqualTo(Color.DARK_BLUE);
    }

    @Test
    void fromString_whenValueIsUnknown_throwsIllegalArgumentException() {
        EnumStringConverter<Color> converter = EnumStringConverter.create(Color.class);

        assertThatThrownBy(() -> converter.fromString("DARK_BLUE"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unable to convert string value 'DARK_BLUE' to enum type");
    }

    @Test
    void type_whenCreatedWithEnumClass_returnsEnumType() {
        assertThat(EnumStringConverter.create(Color.class).type()).isEqualTo(EnhancedType.of(Color.class));
    }

    @Test
    void create_whenToStringValuesRepeat_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> EnumStringConverter.create(SameName.class))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining(SameName.class.getName())
            .hasMessageContaining("toString() values are not unique");
    }

    private enum Color {
        DARK_BLUE("dark-blue"),
        LIGHT_RED("light-red");

        private final String value;

        Color(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    private enum SameName {
        FIRST,
        SECOND;

        @Override
        public String toString() {
            return "same";
        }
    }
}
