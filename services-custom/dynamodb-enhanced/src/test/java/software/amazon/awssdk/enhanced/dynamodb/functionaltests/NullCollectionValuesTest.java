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

package software.amazon.awssdk.enhanced.dynamodb.functionaltests;

import static org.assertj.core.api.Assertions.assertThat;
import static software.amazon.awssdk.enhanced.dynamodb.internal.AttributeValues.nullAttributeValue;
import static software.amazon.awssdk.enhanced.dynamodb.internal.AttributeValues.stringValue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DeleteTableRequest;

public class NullCollectionValuesTest extends LocalDynamoDbSyncTestBase {
    private final DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
                                                                                .dynamoDbClient(getDynamoDbClient())
                                                                                .build();
    private final DynamoDbTable<Book> table = enhancedClient.table(getConcreteTableName("books"),
                                                                    TableSchema.fromBean(Book.class));

    @Before
    public void createTable() {
        table.createTable(r -> r.provisionedThroughput(getDefaultProvisionedThroughput()));
    }

    @After
    public void deleteTable() {
        getDynamoDbClient().deleteTable(DeleteTableRequest.builder()
                                                          .tableName(getConcreteTableName("books"))
                                                          .build());
    }

    @Test
    public void putItem_whenCollectionsHoldNulls_roundTripsNulls() {
        Map<String, Integer> pages = new LinkedHashMap<>();
        pages.put("first", 1);
        pages.put("second", null);
        Map<String, Chapter> chapters = new LinkedHashMap<>();
        chapters.put("first", new Chapter().setText("one"));
        chapters.put("second", null);
        List<String> tags = Arrays.asList("a", null);

        Book book = new Book().setId("123").setPages(pages).setChapters(chapters).setTags(tags);
        table.putItem(book);

        Book result = table.getItem(r -> r.key(k -> k.partitionValue("123")));
        assertThat(result.getPages()).isEqualTo(pages);
        assertThat(result.getChapters()).isEqualTo(chapters);
        assertThat(result.getTags()).isEqualTo(tags);

        Map<String, AttributeValue> stored = getStoredItem("123");
        assertThat(stored.get("pages").m()).containsEntry("second", nullAttributeValue());
        assertThat(stored.get("chapters").m()).containsEntry("second", nullAttributeValue());
        assertThat(stored.get("tags").l()).containsExactly(stringValue("a"), nullAttributeValue());
    }

    @Test
    public void putItem_whenItemWasReadWithNullMapValue_writesItBack() {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("id", stringValue("123"));
        item.put("chapters", AttributeValue.fromM(Collections.singletonMap("first", nullAttributeValue())));
        getDynamoDbClient().putItem(r -> r.tableName(getConcreteTableName("books")).item(item));

        Book book = table.getItem(r -> r.key(k -> k.partitionValue("123")));
        table.putItem(book);

        assertThat(getStoredItem("123")).isEqualTo(item);
    }

    private Map<String, AttributeValue> getStoredItem(String id) {
        return getDynamoDbClient().getItem(r -> r.tableName(getConcreteTableName("books"))
                                                 .key(Collections.singletonMap("id", stringValue(id))))
                                  .item();
    }

    @DynamoDbBean
    public static class Book {
        private String id;
        private Map<String, Integer> pages;
        private Map<String, Chapter> chapters;
        private List<String> tags;

        @DynamoDbPartitionKey
        public String getId() {
            return id;
        }

        public Book setId(String id) {
            this.id = id;
            return this;
        }

        public Map<String, Integer> getPages() {
            return pages;
        }

        public Book setPages(Map<String, Integer> pages) {
            this.pages = pages;
            return this;
        }

        public Map<String, Chapter> getChapters() {
            return chapters;
        }

        public Book setChapters(Map<String, Chapter> chapters) {
            this.chapters = chapters;
            return this;
        }

        public List<String> getTags() {
            return tags;
        }

        public Book setTags(List<String> tags) {
            this.tags = tags;
            return this;
        }
    }

    @DynamoDbBean
    public static class Chapter {
        private String text;

        public String getText() {
            return text;
        }

        public Chapter setText(String text) {
            this.text = text;
            return this;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Chapter && Objects.equals(text, ((Chapter) o).text);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(text);
        }
    }
}
