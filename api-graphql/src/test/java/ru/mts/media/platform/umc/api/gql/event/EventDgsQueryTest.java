package ru.mts.media.platform.umc.api.gql.event;

import com.netflix.graphql.dgs.DgsQueryExecutor;
import org.intellij.lang.annotations.Language;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.mts.media.platform.umc.Application;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
public class EventDgsQueryTest {
    @Autowired
    DgsQueryExecutor dgsQueryExecutor;

    @Test
    void eventsQuery_returnsList() {
        @Language("GraphQL") String query = """
                    query {
                      events {
                        id
                        name
                        startTime
                        endTime
                        venueId
                      }
                    }
                """;
        var result = dgsQueryExecutor.executeAndExtractJsonPath(query, "data.events");
        assertThat(result).isInstanceOf(List.class);
    }

    @Test
    void venuesWithEventsQuery_returnsList() {
        @Language("GraphQL") String query = """
                    query {
                      venues {
                        id
                        name
                        events { id name }
                      }
                    }
                """;
        var result = dgsQueryExecutor.executeAndExtractJsonPath(query, "data.venues");
        assertThat(result).isInstanceOf(List.class);
    }
}
