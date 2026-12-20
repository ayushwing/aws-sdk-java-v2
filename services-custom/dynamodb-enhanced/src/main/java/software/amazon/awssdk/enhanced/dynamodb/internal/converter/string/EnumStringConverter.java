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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import software.amazon.awssdk.annotations.Immutable;
import software.amazon.awssdk.annotations.SdkInternalApi;
import software.amazon.awssdk.annotations.ThreadSafe;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.internal.converter.StringConverter;
import software.amazon.awssdk.utils.Validate;

/**
 * A converter between an {@link Enum} and {@link String}.
 *
 * <p>
 * Uses {@link Enum#toString()} as the string value, the same as
 * {@link software.amazon.awssdk.enhanced.dynamodb.EnumAttributeConverter#create(Class)}, so an enum used as a map key
 * is stored the same way as an enum attribute.
 *
 * <p>
 * Enum types whose {@code toString()} values are not unique are rejected, because their map keys would overwrite each
 * other.
 */
@SdkInternalApi
@ThreadSafe
@Immutable
public final class EnumStringConverter<T extends Enum<T>> implements StringConverter<T> {
    private final Class<T> enumClass;
    private final Map<String, T> enumValueMap;

    private EnumStringConverter(Class<T> enumClass) {
        this.enumClass = enumClass;

        Map<String, T> mutableEnumValueMap = new LinkedHashMap<>();
        for (T enumConstant : enumClass.getEnumConstants()) {
            String key = enumConstant.toString();
            Validate.isTrue(!mutableEnumValueMap.containsKey(key),
                            "Enum type %s can't be used as a map key because its toString() values are not unique. "
                            + "Use a custom AttributeConverter for the map instead.", enumClass.getName());
            mutableEnumValueMap.put(key, enumConstant);
        }
        this.enumValueMap = Collections.unmodifiableMap(mutableEnumValueMap);
    }

    public static <T extends Enum<T>> EnumStringConverter<T> create(Class<T> enumClass) {
        Validate.paramNotNull(enumClass, "enumClass");
        return new EnumStringConverter<>(enumClass);
    }

    @Override
    public EnhancedType<T> type() {
        return EnhancedType.of(enumClass);
    }

    @Override
    public T fromString(String string) {
        T value = enumValueMap.get(string);
        if (value == null) {
            throw new IllegalArgumentException(String.format("Unable to convert string value '%s' to enum type '%s'",
                                                             string, enumClass));
        }
        return value;
    }
}
