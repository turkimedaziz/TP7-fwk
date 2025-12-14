#ifndef MYLIB_H
#define MYLIB_H

#include <stddef.h>

double mean(const double* data, int length);
double variance(const double* data, int length);
double median(double* data, int length);

void convolve1D(const double* signal, int sig_len, const double* kernel, int kern_len, double* result);
void moving_average(const double* signal, int sig_len, int window_size, double* result);

typedef struct {
    double x;
    double y;
} Point;

double distance(Point p1, Point p2);
double angle(Point v1, Point v2);
double dot_product(Point v1, Point v2);

#endif
