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

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.mapper.BeanTableSchema;
import software.amazon.awssdk.enhanced.dynamodb.mapper.testbeans.AbstractBean;

public class DocumentAttributeConverterTest {
    @Test
    public void transformTo_whenNullAttributeValueAndEmptyObjectsArePreserved_returnsNull() {
        TableSchema<AbstractBean> tableSchema = BeanTableSchema.create(AbstractBean.class);
        EnhancedType<AbstractBean> documentType =
            EnhancedType.documentOf(AbstractBean.class, tableSchema, b -> b.preserveEmptyObject(true));
        DocumentAttributeConverter<AbstractBean> converter = DocumentAttributeConverter.create(tableSchema, documentType);

        assertThat(converter.transformTo(nullAttributeValue())).isNull();
    }
}
