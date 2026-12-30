using System;
using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class RetourDAL
    {
        string cs = ConfigurationManager
            .ConnectionStrings["GestionMagasinDB"].ConnectionString;

        // ================= CREATE RETOUR + REINTEGRATE STOCK =================
        public int CreateRetour(int idVente, List<LigneRetour> lignes)
        {
            int idRetour;
            decimal total = 0;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();
                SqlTransaction tr = cn.BeginTransaction();

                try
                {
                    // 1️⃣ Calcul total
                    foreach (var l in lignes)
                        total += l.Quantite * l.PrixUnitaire;

                    // 2️⃣ Insert retour
                    string sqlRetour = @"INSERT INTO Retours(IdVente, TotalRemboursement)
                                         OUTPUT INSERTED.IdRetour
                                         VALUES(@IdVente, @Total)";

                    SqlCommand cmdRetour = new SqlCommand(sqlRetour, cn, tr);
                    cmdRetour.Parameters.AddWithValue("@IdVente", idVente);
                    cmdRetour.Parameters.AddWithValue("@Total", total);

                    idRetour = (int)cmdRetour.ExecuteScalar();

                    // 3️⃣ Insert lignes + reintegrate stock
                    foreach (var l in lignes)
                    {
                        string sqlLigne = @"INSERT INTO LigneRetours
                                            (IdRetour, IdProduit, Quantite, PrixUnitaire)
                                            VALUES(@IdRetour, @IdProduit, @Qte, @Prix)";

                        SqlCommand cmdLigne = new SqlCommand(sqlLigne, cn, tr);
                        cmdLigne.Parameters.AddWithValue("@IdRetour", idRetour);
                        cmdLigne.Parameters.AddWithValue("@IdProduit", l.IdProduit);
                        cmdLigne.Parameters.AddWithValue("@Qte", l.Quantite);
                        cmdLigne.Parameters.AddWithValue("@Prix", l.PrixUnitaire);
                        cmdLigne.ExecuteNonQuery();

                        // 🔁 REINTEGRATE STOCK
                        string sqlStock = @"UPDATE Produits
                                            SET QuantiteStock = QuantiteStock + @Qte
                                            WHERE IdProduit = @IdProduit";

                        SqlCommand cmdStock = new SqlCommand(sqlStock, cn, tr);
                        cmdStock.Parameters.AddWithValue("@Qte", l.Quantite);
                        cmdStock.Parameters.AddWithValue("@IdProduit", l.IdProduit);
                        cmdStock.ExecuteNonQuery();
                    }

                    tr.Commit();
                    return idRetour;
                }
                catch
                {
                    tr.Rollback();
                    throw;
                }
            }
        }

        // ================= GET RETOUR =================
        public RetourViewModel GetRetour(int idRetour)
        {
            RetourViewModel retour = null;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                cn.Open();

                var cmd = new SqlCommand(
                    "SELECT * FROM Retours WHERE IdRetour=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", idRetour);

                var dr = cmd.ExecuteReader();
                if (dr.Read())
                {
                    retour = new RetourViewModel
                    {
                        IdRetour = idRetour,
                        IdVente = (int)dr["IdVente"],
                        DateRetour = (DateTime)dr["DateRetour"],
                        TotalRemboursement = (decimal)dr["TotalRemboursement"],
                        Lignes = new List<LigneRetourViewModel>()
                    };
                }
                dr.Close();

                var cmd2 = new SqlCommand(@"
                    SELECT p.Nom, lr.Quantite, lr.PrixUnitaire
                    FROM LigneRetours lr
                    JOIN Produits p ON p.IdProduit = lr.IdProduit
                    WHERE lr.IdRetour=@Id", cn);

                cmd2.Parameters.AddWithValue("@Id", idRetour);
                var dr2 = cmd2.ExecuteReader();

                while (dr2.Read())
                {
                    retour.Lignes.Add(new LigneRetourViewModel
                    {
                        Produit = dr2["Nom"].ToString(),
                        Quantite = (int)dr2["Quantite"],
                        PrixUnitaire = (decimal)dr2["PrixUnitaire"]
                    });
                }
            }

            return retour;
        }
    }
}
