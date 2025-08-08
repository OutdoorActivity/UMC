package ru.mts.media.platform.umc.domain.scalar;

import com.netflix.graphql.dgs.DgsScalar;
import graphql.language.StringValue;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@DgsScalar(name = "LocalDateTime")
public class EventLocalDateTimeScalar implements Coercing<LocalDateTime, String> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public String serialize(Object dataFetcherResult) throws CoercingSerializeException {
        if (dataFetcherResult instanceof LocalDateTime) {
            return FORMATTER.format((LocalDateTime) dataFetcherResult);
        }
        throw new CoercingSerializeException("Expected a LocalDateTime object.");
    }

    @Override
    public LocalDateTime parseValue(Object input) throws CoercingParseValueException {
        if (input instanceof String) {
            try {
                return LocalDateTime.parse((String) input, FORMATTER);
            } catch (DateTimeParseException e) {
                throw new CoercingParseValueException("Invalid LocalDateTime string: " + input);
            }
        }
        throw new CoercingParseValueException("Expected a String.");
    }

    @Override
    public LocalDateTime parseLiteral(Object input) throws CoercingParseLiteralException {
        if (input instanceof StringValue) {
            try {
                return LocalDateTime.parse(((StringValue) input).getValue(), FORMATTER);
            } catch (DateTimeParseException e) {
                throw new CoercingParseLiteralException("Invalid LocalDateTime literal: " + input);
            }
        }
        throw new CoercingParseLiteralException("Expected a StringValue.");
    }
}
