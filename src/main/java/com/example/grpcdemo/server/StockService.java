package com.example.grpcdemo.server;

import com.example.grpcdemo.Stock;
import com.example.grpcdemo.StockRequest;
import com.example.grpcdemo.StockResponse;
import com.example.grpcdemo.StockServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

@GrpcService
public class StockService extends StockServiceGrpc.StockServiceImplBase {
	private static final Map<String, Double> STOCK_PRICES = Map.of(
			"AAPL", 189.84,
			"GOOGL", 176.42,
			"MSFT", 425.22
	);

	@Override
	public void getStock(StockRequest request, StreamObserver<StockResponse> responseObserver) {
		String symbol = request.getStockSymbol().trim().toUpperCase();
		List<Map.Entry<String, Double>> matchingStocks = new ArrayList<>();
		if (symbol.isEmpty()) {
			matchingStocks.addAll(STOCK_PRICES.entrySet());
		} else {
			Double price = STOCK_PRICES.get(symbol);
			if (price == null) {
				responseObserver.onError(Status.NOT_FOUND
						.withDescription("No demo price found for stock symbol: " + symbol)
						.asRuntimeException());
				return;
			}
			matchingStocks.add(Map.entry(symbol, price));
		}

		StockResponse.Builder response = StockResponse.newBuilder();
		for (Map.Entry<String, Double> stock : matchingStocks) {
			response.addStocks(Stock.newBuilder()
					.setStockSymbol(stock.getKey())
					.setStockPrice(stock.getValue()));
		}

		responseObserver.onNext(response.build());
		responseObserver.onCompleted();
	}
}
