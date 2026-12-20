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

package software.amazon.awssdk.enhanced.dynamodb.mapper.testbeans;

import java.util.Map;
import java.util.Objects;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class EnumKeyMapBean {
    private String id;
    private Map<EnumBean.TestEnum, Integer> enumKeyMap;

    @DynamoDbPartitionKey
    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Map<EnumBean.TestEnum, Integer> getEnumKeyMap() {
        return enumKeyMap;
    }

    public void setEnumKeyMap(Map<EnumBean.TestEnum, Integer> enumKeyMap) {
        this.enumKeyMap = enumKeyMap;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EnumKeyMapBean that = (EnumKeyMapBean) o;
        return Objects.equals(id, that.id) &&
            Objects.equals(enumKeyMap, that.enumKeyMap);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, enumKeyMap);
    }
}
