using System;
using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class AchatDAL
    {
        private readonly string cs =
            ConfigurationManager.ConnectionStrings["GestionMagasinDB"].ConnectionString;

        // =========================
        // CREATE ACHAT + UPDATE STOCK
        // =========================
        public void CreateAchat(int produitId, int fournisseurId, int quantite, decimal prixAchat)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();
                SqlTransaction tr = cn.BeginTransaction();

                try
                {
                    // 1️⃣ Créer achat
                    string sqlAchat = @"INSERT INTO Achats (DateAchat, IdFournisseur)
                                        OUTPUT INSERTED.IdAchat
                                        VALUES (GETDATE(), @Fournisseur)";

                    SqlCommand cmdAchat = new SqlCommand(sqlAchat, cn, tr);
                    cmdAchat.Parameters.AddWithValue("@Fournisseur", fournisseurId);

                    int idAchat = (int)cmdAchat.ExecuteScalar();

                    // 2️⃣ Créer ligne achat
                    string sqlLigne = @"INSERT INTO LigneAchats
                                        (IdAchat, IdProduit, Quantite, PrixAchat)
                                        VALUES (@Achat, @Produit, @Qte, @Prix)";

                    SqlCommand cmdLigne = new SqlCommand(sqlLigne, cn, tr);
                    cmdLigne.Parameters.AddWithValue("@Achat", idAchat);
                    cmdLigne.Parameters.AddWithValue("@Produit", produitId);
                    cmdLigne.Parameters.AddWithValue("@Qte", quantite);
                    cmdLigne.Parameters.AddWithValue("@Prix", prixAchat);
                    cmdLigne.ExecuteNonQuery();

                    // 3️⃣ Réintégrer stock
                    string sqlStock = @"UPDATE Produits
                                        SET QuantiteStock = QuantiteStock + @Qte
                                        WHERE IdProduit = @Id";

                    SqlCommand cmdStock = new SqlCommand(sqlStock, cn, tr);
                    cmdStock.Parameters.AddWithValue("@Qte", quantite);
                    cmdStock.Parameters.AddWithValue("@Id", produitId);
                    cmdStock.ExecuteNonQuery();

                    tr.Commit();
                }
                catch
                {
                    tr.Rollback();
                    throw;
                }
            }
        }

        // =========================
        // GET ACHAT (DETAILS + PDF)
        // =========================
        public AchatViewModel GetAchat(int id)
        {
            AchatViewModel achat = null;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();

                // Achat
                SqlCommand cmd = new SqlCommand(
                    "SELECT IdAchat, DateAchat FROM Achats WHERE IdAchat=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", id);

                SqlDataReader dr = cmd.ExecuteReader();
                if (dr.Read())
                {
                    achat = new AchatViewModel
                    {
                        IdAchat = (int)dr["IdAchat"],
                        DateAchat = (DateTime)dr["DateAchat"],
                        Lignes = new List<LigneAchatVM>()
                    };
                }
                dr.Close();

                if (achat == null)
                    return null;

                // Lignes achat
                SqlCommand cmd2 = new SqlCommand(@"
                    SELECT p.Nom, la.Quantite, la.PrixAchat
                    FROM LigneAchats la
                    JOIN Produits p ON p.IdProduit = la.IdProduit
                    WHERE la.IdAchat = @Id", cn);

                cmd2.Parameters.AddWithValue("@Id", id);

                SqlDataReader dr2 = cmd2.ExecuteReader();
                decimal total = 0;

                while (dr2.Read())
                {
                    int q = (int)dr2["Quantite"];
                    decimal p = (decimal)dr2["PrixAchat"];

                    achat.Lignes.Add(new LigneAchatVM
                    {
                        Produit = dr2["Nom"].ToString(),
                        Quantite = q,
                        PrixAchat = p
                    });

                    total += q * p;
                }

                achat.Total = total;
            }

            return achat;
        }
        public int GetLastAchatId()
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();
                SqlCommand cmd = new SqlCommand(
                    "SELECT TOP 1 IdAchat FROM Achats ORDER BY IdAchat DESC", cn);
                return (int)cmd.ExecuteScalar();
            }
        }

    }


}


