#include "mylib.h"
#include <math.h>
#include <stdlib.h>
#include <string.h>

int compare_doubles(const void* a, const void* b) {
    double arg1 = *(const double*)a;
    double arg2 = *(const double*)b;
    if (arg1 < arg2) return -1;
    if (arg1 > arg2) return 1;
    return 0;
}

double mean(const double* data, int length) {
    if (length <= 0) return 0.0;
    double sum = 0.0;
    for (int i = 0; i < length; i++) {
        sum += data[i];
    }
    return sum / length;
}

double variance(const double* data, int length) {
    if (length <= 1) return 0.0;
    double m = mean(data, length);
    double sum_sq_diff = 0.0;
    for (int i = 0; i < length; i++) {
        double diff = data[i] - m;
        sum_sq_diff += diff * diff;
    }
    return sum_sq_diff / length;
}

double median(double* data, int length) {
    if (length <= 0) return 0.0;
    qsort(data, length, sizeof(double), compare_doubles);
    if (length % 2 == 0) {
        return (data[length/2 - 1] + data[length/2]) / 2.0;
    } else {
        return data[length/2];
    }
}

void convolve1D(const double* signal, int sig_len, const double* kernel, int kern_len, double* result) {
    int res_len = sig_len + kern_len - 1;
    for (int i = 0; i < res_len; i++) {
        result[i] = 0.0;
        for (int j = 0; j < kern_len; j++) {
            int k = i - j;
            if (k >= 0 && k < sig_len) {
                result[i] += signal[k] * kernel[j];
            }
        }
    }
}

void moving_average(const double* signal, int sig_len, int window_size, double* result) {
    if (window_size <= 0 || window_size > sig_len) return;
    
    int res_len = sig_len - window_size + 1;
    
    for (int i = 0; i < res_len; i++) {
        double sum = 0.0;
        for (int j = 0; j < window_size; j++) {
            sum += signal[i + j];
        }
        result[i] = sum / window_size;
    }
}

double distance(Point p1, Point p2) {
    double dx = p1.x - p2.x;
    double dy = p1.y - p2.y;
    return sqrt(dx*dx + dy*dy);
}

double dot_product(Point v1, Point v2) {
    return v1.x * v2.x + v1.y * v2.y;
}

double angle(Point v1, Point v2) {
    double dot = dot_product(v1, v2);
    double mag1 = sqrt(v1.x*v1.x + v1.y*v1.y);
    double mag2 = sqrt(v2.x*v2.x + v2.y*v2.y);
    if (mag1 == 0 || mag2 == 0) return 0.0;
    return acos(dot / (mag1 * mag2));
}
