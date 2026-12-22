package com.example.grpcdemo.server;

import com.example.grpcdemo.Stock;
import com.example.grpcdemo.StockRequest;
import com.example.grpcdemo.StockStreamServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.Map;

@GrpcService
public class StockStreamService extends StockStreamServiceGrpc.StockStreamServiceImplBase {
	private static final Map<String, Double> STOCK_PRICES = Map.of(
			"AAPL", 189.84,
			"GOOGL", 176.42,
			"MSFT", 425.22
	);

	@Override
	public void streamStocks(StockRequest request, StreamObserver<Stock> responseObserver) {
		String symbol = request.getStockSymbol().trim().toUpperCase();
		if (symbol.isEmpty()) {
			STOCK_PRICES.forEach((stockSymbol, stockPrice) -> responseObserver.onNext(
					Stock.newBuilder()
							.setStockSymbol(stockSymbol)
							.setStockPrice(stockPrice)
							.build()));
		} else {
			Double price = STOCK_PRICES.get(symbol);
			if (price == null) {
				responseObserver.onError(Status.NOT_FOUND
						.withDescription("No demo price found for stock symbol: " + symbol)
						.asRuntimeException());
				return;
			}
			responseObserver.onNext(Stock.newBuilder()
					.setStockSymbol(symbol)
					.setStockPrice(price)
					.build());
		}
		responseObserver.onCompleted();
	}
}
