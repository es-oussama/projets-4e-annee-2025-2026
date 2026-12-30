using System;
using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class FactureDAL
    {
        private readonly string cs =
            ConfigurationManager.ConnectionStrings["GestionMagasinDB"].ConnectionString;

        public FactureViewModel GetFacture(int idVente)
        {
            FactureViewModel facture = null;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();

                // Vente
                SqlCommand cmd = new SqlCommand(
                    "SELECT IdVente, DateVente, Total FROM Ventes WHERE IdVente=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", idVente);

                var dr = cmd.ExecuteReader();
                if (dr.Read())
                {
                    facture = new FactureViewModel
                    {
                        IdVente = (int)dr["IdVente"],
                        DateVente = (DateTime)dr["DateVente"],
                        Total = (decimal)dr["Total"],
                        Lignes = new List<LigneFactureViewModel>()
                    };
                }
                dr.Close();

                if (facture == null)
                    return null;

                // Lignes
                SqlCommand cmd2 = new SqlCommand(@"
                    SELECT p.Nom, lv.Quantite, lv.PrixUnitaire
                    FROM LigneVentes lv
                    JOIN Produits p ON p.IdProduit = lv.IdProduit
                    WHERE lv.IdVente = @Id", cn);

                cmd2.Parameters.AddWithValue("@Id", idVente);
                var dr2 = cmd2.ExecuteReader();

                while (dr2.Read())
                {
                    facture.Lignes.Add(new LigneFactureViewModel
                    {
                        Produit = dr2["Nom"].ToString(),
                        Quantite = (int)dr2["Quantite"],
                        PrixUnitaire = (decimal)dr2["PrixUnitaire"]
                    });
                }
            }

            return facture;
        }
    }
}
