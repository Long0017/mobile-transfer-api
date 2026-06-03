package com.jdb.mbapi.transtermbapi.model.lapnet;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

@Data
@JsonPropertyOrder({ "USD" })
public class FeelistUsd {

	@JsonProperty("USD")
	private List<Usd> USD = null;
}
