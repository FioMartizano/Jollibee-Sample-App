package com.example.martizano_jollibeeapp;

public class Computations {

    //subtotal
    public static double subtotalCalcu(int[] prices, int[] quantities) {
        double subtotal = 0;
        for (int i = 0; i < prices.length; i++) {
            subtotal += prices[i] * quantities[i];
        }
        return subtotal;
    }

    //vat
    public static double vatCalcu(double subtotal) {
        return subtotal * 0.10;
    }

    //total
    public static double totalCalcu(double subtotal, double vat) {
        return subtotal + vat;
    }
}
