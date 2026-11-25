package com.bybit.merkle.generic;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.EnumMap;

@JsonDeserialize(using = Balance50V3.BalanceDeserializer.class)
public class Balance50V3 extends Balance<Asset50V3> {

    public Balance50V3() {
        balances = new EnumMap<>(Asset50V3.class);
    }

    @Override
    public boolean validate() {
        try {
            for (Asset50V3 asset : Asset50V3.getBalances()) {
                new BigDecimal(balances.get(asset));
            }
        } catch (NullPointerException | NumberFormatException e) {
            return false;
        }
        return true;
    }

    @Override
    public Balance<Asset50V3> add(Balance<Asset50V3> other) {
        Balance50V3 res = new Balance50V3();
        for (Asset50V3 asset : Asset50V3.getBalances()) {
            BigDecimal thisValue = new BigDecimal(this.balances.get(asset));
            BigDecimal otherValue = new BigDecimal(other.balances.get(asset));
            BigDecimal sum = thisValue.add(otherValue).setScale(asset.getScale(), asset.getMode());
            res.balances.put(asset, sum.toPlainString());
        }
        return res;
    }

    public static class BalanceDeserializer extends JsonDeserializer<Balance50V3> {

        @Override
        public Balance50V3 deserialize(
                JsonParser parser, DeserializationContext deserializationContext)
                throws IOException {
            Balance50V3 balance = new Balance50V3();
            EnumMap<Asset50V3, String> balanceMap = balance.getBalances();

            JsonToken currentToken = parser.nextToken();
            while (currentToken != JsonToken.END_OBJECT) {
                Asset50V3 asset = Asset50V3.valueOf(parser.getCurrentName());
                parser.nextToken();
                balanceMap.put(asset, parser.getText());
                currentToken = parser.nextToken();
            }

            return balance;
        }
    }
}
