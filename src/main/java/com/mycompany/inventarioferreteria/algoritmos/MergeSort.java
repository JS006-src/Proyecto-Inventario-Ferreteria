package com.mycompany.inventarioferreteria.algoritmos;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Producto;
import java.util.ArrayList;
import java.util.List;
public class MergeSort {

    public static void sortByPrice(List<Producto> list){
        mergeSort(list, 0, list.size() - 1);
    }

    private static void mergeSort(List<Producto> list, int left, int right){
        if (left < right){
            int mid = (left + right) / 2;
            mergeSort(list,left,mid);
            mergeSort(list,mid + 1, right);
            merge(list, left, mid, right);
        }
    }

    private static void merge(List<Producto> list, int left, int mid, int right){
        List<Producto> first = new ArrayList<>(list.subList(left, mid + 1));
        List<Producto> second = new ArrayList<>(list.subList(mid + 1, right + 1));

        int i = 0;    
        int j = 0;    
        int k = left; 

        while (i < first.size() && j < second.size()){
            if (first.get(i).getPrice().compareTo(second.get(j).getPrice()) <= 0){
                list.set(k, first.get(i));
                i++;
            } else {
                list.set(k, second.get(j));
                j++;
            }
            k++;
        }
        while (i < first.size()){ 
            list.set(k, first.get(i));
            i++;
            k++;
        }
        while (j < second.size()){
            list.set(k, second.get(j));
            j++;
            k++;
        }
    }
}
