package com.example.accurancymobileapp.response;

import com.example.accurancymobileapp.model.clsAportes;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;


public class ApiResponse {
   private boolean sucesso;
   private String mensagem;
  
   @SerializedName(value = "ativos", alternate = {"aportes"})
   private ArrayList<clsAportes> aportes;
   public boolean isSucesso() {
       return sucesso;
   }

    public String getMensagem() {
       return mensagem;
   }

    public ArrayList<clsAportes> getLista() {
        return aportes;
    }
}
