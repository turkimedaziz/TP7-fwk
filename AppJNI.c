#include <jni.h>
#include "AppJNI.h"
#include "mylib.h"
#include <stdlib.h>

double* getDoubleArray(JNIEnv *env, jdoubleArray arr, int* len) {
    *len = (*env)->GetArrayLength(env, arr);
    return (*env)->GetDoubleArrayElements(env, arr, NULL);
}

void releaseDoubleArray(JNIEnv *env, jdoubleArray arr, double* elems) {
    (*env)->ReleaseDoubleArrayElements(env, arr, elems, 0);
}

JNIEXPORT jdouble JNICALL Java_AppJNI_mean(JNIEnv *env, jobject obj, jdoubleArray data) {
    int len;
    double* c_data = getDoubleArray(env, data, &len);
    double res = mean(c_data, len);
    releaseDoubleArray(env, data, c_data);
    return res;
}

JNIEXPORT jdouble JNICALL Java_AppJNI_variance(JNIEnv *env, jobject obj, jdoubleArray data) {
    int len;
    double* c_data = getDoubleArray(env, data, &len);
    double res = variance(c_data, len);
    releaseDoubleArray(env, data, c_data);
    return res;
}

JNIEXPORT jdouble JNICALL Java_AppJNI_median(JNIEnv *env, jobject obj, jdoubleArray data) {
    int len;
    double* c_data = getDoubleArray(env, data, &len);
    double res = median(c_data, len);
    releaseDoubleArray(env, data, c_data);
    return res;
}

JNIEXPORT jdoubleArray JNICALL Java_AppJNI_convolve1D(JNIEnv *env, jobject obj, jdoubleArray signal, jdoubleArray kernel) {
    int s_len, k_len;
    double* s_data = getDoubleArray(env, signal, &s_len);
    double* k_data = getDoubleArray(env, kernel, &k_len);
    
    int res_len = s_len + k_len - 1;
    double* res_data = (double*)malloc(res_len * sizeof(double));
    
    convolve1D(s_data, s_len, k_data, k_len, res_data);
    
    jdoubleArray result = (*env)->NewDoubleArray(env, res_len);
    (*env)->SetDoubleArrayRegion(env, result, 0, res_len, res_data);
    
    free(res_data);
    releaseDoubleArray(env, signal, s_data);
    releaseDoubleArray(env, kernel, k_data);
    
    return result;
}

JNIEXPORT jdoubleArray JNICALL Java_AppJNI_movingAverage(JNIEnv *env, jobject obj, jdoubleArray signal, jint windowSize) {
    int s_len;
    double* s_data = getDoubleArray(env, signal, &s_len);
    
    if (windowSize <= 0 || windowSize > s_len) {
        releaseDoubleArray(env, signal, s_data);
        return NULL; 
    }

    int res_len = s_len - windowSize + 1;
    double* res_data = (double*)malloc(res_len * sizeof(double));
    
    moving_average(s_data, s_len, windowSize, res_data);
    
    jdoubleArray result = (*env)->NewDoubleArray(env, res_len);
    (*env)->SetDoubleArrayRegion(env, result, 0, res_len, res_data);
    
    free(res_data);
    releaseDoubleArray(env, signal, s_data);
    
    return result;
}

JNIEXPORT jdouble JNICALL Java_AppJNI_distance(JNIEnv *env, jobject obj, jdouble x1, jdouble y1, jdouble x2, jdouble y2) {
    Point p1 = {x1, y1};
    Point p2 = {x2, y2};
    return distance(p1, p2);
}

JNIEXPORT jdouble JNICALL Java_AppJNI_angle(JNIEnv *env, jobject obj, jdouble x1, jdouble y1, jdouble x2, jdouble y2) {
    Point p1 = {x1, y1};
    Point p2 = {x2, y2};
    return angle(p1, p2);
}

JNIEXPORT jdouble JNICALL Java_AppJNI_dotProduct(JNIEnv *env, jobject obj, jdouble x1, jdouble y1, jdouble x2, jdouble y2) {
    Point p1 = {x1, y1};
    Point p2 = {x2, y2};
    return dot_product(p1, p2);
}
